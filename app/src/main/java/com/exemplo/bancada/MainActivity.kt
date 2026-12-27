package com.exemplo.bancada

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exemplo.bancada.device.DeviceConfig

private const val FREEFORM_FEATURE = "android.software.freeform_window_management"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val freeformAvailable = packageManager.hasSystemFeature(FREEFORM_FEATURE)

        setContent {
            MaterialTheme {
                HomeScreen(freeformAvailable = freeformAvailable)
            }
        }
    }
}

@Composable
fun HomeScreen(freeformAvailable: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Bancada",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(text = "Perfil: ${DeviceConfig.PROFILE_NAME}")
        Text(text = "Máximo de janelas: ${DeviceConfig.MAX_WINDOWS}")
        Text(
            text = if (freeformAvailable) {
                "Janelas livres: disponível"
            } else {
                "Janelas livres: não disponível"
            }
        )
    }
}
