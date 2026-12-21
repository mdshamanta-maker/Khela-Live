package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KhelaLiveApp
import com.example.ui.theme.KhelaLiveTheme
import com.example.ui.viewmodel.BroadcastViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KhelaLiveTheme {
                val broadcastViewModel: BroadcastViewModel = viewModel()
                KhelaLiveApp(viewModel = broadcastViewModel)
            }
        }
    }
}
