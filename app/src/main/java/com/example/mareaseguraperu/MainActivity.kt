package com.example.mareaseguraperu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mareaseguraperu.ui.marine.MarineDashboardScreen
import com.example.mareaseguraperu.ui.theme.MareaSeguraPeruTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MareaSeguraPeruTheme {
                MarineDashboardScreen()
            }
        }
    }
}
