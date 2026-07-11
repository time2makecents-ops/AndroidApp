package com.time2makecents.jrvoicetest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.time2makecents.jrvoicetest.ui.JrVoiceScreen
import com.time2makecents.jrvoicetest.ui.JrVoiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JrVoiceTheme {
                JrVoiceScreen(viewModel = viewModel())
            }
        }
    }
}
