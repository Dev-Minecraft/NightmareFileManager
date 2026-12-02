package dev.minecraft.nightmarefilemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NightmareColors = darkColorScheme(
    primary = Color(0xFFB58CFF),
    secondary = Color(0xFFFF526F),
    background = Color(0xFF101014),
    surface = Color(0xFF19191F),
    surfaceVariant = Color(0xFF272630)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = NightmareColors) {
                FileBrowserScreen()
            }
        }
    }
}
