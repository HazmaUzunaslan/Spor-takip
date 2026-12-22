package com.example.antrenmansayaci

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.antrenmansayaci.ui.AntrenmanUygulamasi
import com.example.antrenmansayaci.ui.AntrenmanViewModel

private val AcikTemaRenkleri = lightColorScheme(
    primary = Color(0xFF283593),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EAF6),
    onPrimaryContainer = Color(0xFF1A237E),
    background = Color(0xFFF8F9FC),
    onBackground = Color(0xFF1A1F36),
    surface = Color.White,
    onSurface = Color(0xFF1A1F36),
    surfaceVariant = Color(0xFFEEF1F7),
    onSurfaceVariant = Color(0xFF5F6B82)
)

@Composable
private fun AntrenmanTema(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AcikTemaRenkleri,
        content = content
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AntrenmanTema {
                val viewModel: AntrenmanViewModel = viewModel()
                AntrenmanUygulamasi(viewModel)
            }
        }
    }
}
