package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.UniAtlasApp
import com.example.ui.state.UniAtlasViewModel
import com.example.ui.theme.UniAtlasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UniAtlasTheme {
                val vm: UniAtlasViewModel = viewModel()
                UniAtlasApp(viewModel = vm)
            }
        }
    }
}
