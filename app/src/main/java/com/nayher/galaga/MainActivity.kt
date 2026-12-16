package com.nayher.galaga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.nayher.galaga.ui.GalagaGameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Color(0xFF050505),
                surface = Color(0xFF151515),
                primary = Color(0xFFE32636),
                secondary = Color(0xFFF5F5F5)
            )) {
                GalagaGameScreen()
            }
        }
    }
}
