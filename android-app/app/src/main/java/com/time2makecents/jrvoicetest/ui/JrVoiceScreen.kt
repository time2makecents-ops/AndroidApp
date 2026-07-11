package com.time2makecents.jrvoicetest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val voiceStyles = listOf("neutral", "happy", "sad", "angry", "excited", "calm")

@Composable
fun JrVoiceScreen(viewModel: JrVoiceViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    JrVoiceScreenContent(
        state = state,
        onTextChanged = viewModel::onTextChanged,
        onStyleChanged = viewModel::onStyleChanged,
        onSpeak = viewModel::speak,
        onStop = viewModel::stop,
        onRefresh = viewModel::refreshHealth,
    )
}

@Composable
fun JrVoiceScreenContent(
    state: JrVoiceUiState,
    onTextChanged: (String) -> Unit,
    onStyleChanged: (String) -> Unit,
    onSpeak: () -> Unit,
    onStop: () -> Unit,
    onRefresh: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF334155),
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "JR Voice Test",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Local XTTS-v2 playback via the phone or emulator.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD1D5DB),
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Connection",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = state.isConnected,
                            onClick = onRefresh,
                            label = { Text(if (state.isConnected) "Connected" else "Disconnected") },
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (state.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(22.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFFBBF24),
                            )
                        }
                    }
                    Text(
                        text = "Service: ${state.apiBaseUrl}",
                        color = Color(0xFFD1D5DB),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Model: ${state.modelIdentifier} on ${state.deviceLabel}",
                        color = Color(0xFFD1D5DB),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (state.isBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Text",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    BasicTextField(
                        value = state.text,
                        onValueChange = onTextChanged,
                        textStyle = TextStyle(color = Color.White, fontSize = MaterialTheme.typography.bodyLarge.fontSize),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                    )
                    Text(
                        text = "Voice",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = "JR",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true,
                    )
                    Text(
                        text = "Style",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        voiceStyles.chunked(3).forEach { rowStyles ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowStyles.forEach { style ->
                                    FilterChip(
                                        selected = state.style == style,
                                        onClick = { onStyleChanged(style) },
                                        label = { Text(style.replaceFirstChar { it.uppercase() }) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onSpeak,
                    enabled = !state.isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Speak")
                }
                Button(
                    onClick = onStop,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Stop")
                }
            }

            if (!state.errorMessage.isNullOrBlank()) {
                Text(
                    text = state.errorMessage,
                    color = Color(0xFFFCA5A5),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Text(
                text = state.statusMessage,
                color = Color(0xFFE2E8F0),
                textAlign = TextAlign.Start,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
