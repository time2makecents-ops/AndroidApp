package com.time2makecents.jrvoicetest.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.time2makecents.jrvoicetest.BuildConfig
import com.time2makecents.jrvoicetest.data.HealthInfo
import com.time2makecents.jrvoicetest.data.PlaybackController
import com.time2makecents.jrvoicetest.data.SpeakRequest
import com.time2makecents.jrvoicetest.data.TtsApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

data class JrVoiceUiState(
    val text: String = BuildConfig.DEFAULT_TEXT,
    val voice: String = "jr",
    val style: String = "neutral",
    val isConnected: Boolean = false,
    val isBusy: Boolean = false,
    val isPlaying: Boolean = false,
    val statusMessage: String = "Idle",
    val errorMessage: String? = null,
    val apiBaseUrl: String = BuildConfig.API_BASE_URL,
    val modelIdentifier: String = "tts_models/multilingual/multi-dataset/xtts_v2",
    val deviceLabel: String = "unknown",
)

class JrVoiceViewModel(application: Application) : AndroidViewModel(application) {
    private val apiClient = TtsApiClient(BuildConfig.API_BASE_URL)
    private val playbackController = PlaybackController(application)
    private val _uiState = MutableStateFlow(JrVoiceUiState())
    val uiState: StateFlow<JrVoiceUiState> = _uiState.asStateFlow()

    init {
        refreshHealth()
    }

    fun onTextChanged(value: String) {
        _uiState.update { it.copy(text = value) }
    }

    fun onStyleChanged(value: String) {
        _uiState.update { it.copy(style = value) }
    }

    fun refreshHealth() {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { apiClient.health() }
            }.onSuccess { health ->
                updateFromHealth(health)
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isConnected = false,
                        statusMessage = "Service unavailable",
                        errorMessage = throwable.message ?: "Health check failed",
                    )
                }
            }
        }
    }

    fun speak() {
        val current = _uiState.value
        if (current.isBusy) return
        if (current.text.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Text cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null, statusMessage = "Generating audio") }
            runCatching {
                withContext(Dispatchers.IO) {
                    apiClient.speak(
                        SpeakRequest(
                            text = current.text,
                            voice = current.voice,
                            style = current.style,
                            language = "en",
                        ),
                    )
                }
            }.onSuccess { audio ->
                _uiState.update { it.copy(isBusy = false, statusMessage = "Playing audio", isPlaying = true) }
                playbackController.play(
                    wavBytes = audio,
                    onError = { message ->
                        _uiState.update {
                            it.copy(
                                isBusy = false,
                                isPlaying = false,
                                statusMessage = "Playback failed",
                                errorMessage = message,
                            )
                        }
                    },
                    onComplete = {
                        _uiState.update {
                            it.copy(
                                isBusy = false,
                                isPlaying = false,
                                statusMessage = "Playback finished",
                            )
                        }
                    },
                )
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        isPlaying = false,
                        statusMessage = "Request failed",
                        errorMessage = throwable.message ?: "Speak request failed",
                    )
                }
            }
        }
    }

    fun stop() {
        playbackController.stop()
        _uiState.update {
            it.copy(isBusy = false, isPlaying = false, statusMessage = "Stopped")
        }
    }

    private fun updateFromHealth(health: HealthInfo) {
        _uiState.update {
            it.copy(
                isConnected = health.serviceRunning,
                modelIdentifier = health.modelIdentifier,
                deviceLabel = health.computeDevice,
                statusMessage = if (health.serviceRunning) {
                    if (health.modelLoaded) "Connected" else "Connected, model not yet loaded"
                } else {
                    "Service unavailable"
                },
                errorMessage = null,
            )
        }
    }

    override fun onCleared() {
        playbackController.stop()
        super.onCleared()
    }
}
