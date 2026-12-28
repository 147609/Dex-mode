package com.exemplo.bancada

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exemplo.bancada.device.DeviceConfig
import rikka.shizuku.Shizuku

// Feature oficial do Android que indica suporte a janelas livres (freeform).
private const val FREEFORM_FEATURE = "android.software.freeform_window_management"

class MainActivity : ComponentActivity() {

    private val shizukuStatus = mutableStateOf("aguardando verificação")
    private val logLines = mutableStateOf<List<String>>(emptyList())

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == ShizukuActivation.PERMISSION_REQUEST_CODE) {
                shizukuStatus.value = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    "permissão concedida"
                } else {
                    "permissão negada"
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val freeformAvailable = packageManager.hasSystemFeature(FREEFORM_FEATURE)
        Shizuku.addRequestPermissionResultListener(permissionListener)

        setContent {
            MaterialTheme {
                HomeScreen(
                    freeformAvailable = freeformAvailable,
                    shizukuStatus = shizukuStatus.value,
                    logLines = logLines.value,
                    onCheck = { checkShizuku() },
                    onRequest = {
                        if (ShizukuActivation.isBinderAlive()) {
                            ShizukuActivation.requestPermission()
                        } else {
                            checkShizuku()
                        }
                    },
                    onActivate = { activateFreeform() }
                )
            }
        }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun checkShizuku() {
        shizukuStatus.value = when {
            !ShizukuActivation.isBinderAlive() ->
                "Shizuku não está rodando. Abra o app Shizuku e inicie o serviço."
            !ShizukuActivation.hasPermission() ->
                "Shizuku rodando, sem permissão. Toque em Pedir permissão."
            else -> "Shizuku rodando e com permissão."
        }
    }

    private fun activateFreeform() {
        if (!ShizukuActivation.isBinderAlive() || !ShizukuActivation.hasPermission()) {
            checkShizuku()
            return
        }
        shizukuStatus.value = "conectando ao serviço privilegiado..."
        ShizukuActivation.bind(
            context = this,
            onConnected = { service ->
                // Em thread separada, para não bloquear a tela durante o IPC.
                Thread {
                    val results = ShizukuActivation.applyFreeform(service)
                    runOnUiThread {
                        logLines.value = results
                        shizukuStatus.value =
                            "comandos enviados. Reinicie o aparelho se o recurso não aparecer."
                    }
                }.start()
            },
            onFailed = { msg ->
                runOnUiThread { shizukuStatus.value = msg }
            }
        )
    }
}

@Composable
fun HomeScreen(
    freeformAvailable: Boolean,
    shizukuStatus: String,
    logLines: List<String>,
    onCheck: () -> Unit,
    onRequest: () -> Unit,
    onActivate: () -> Unit
) {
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
                "Janelas livres: não disponível (precisa de ativação)"
            }
        )

        Spacer(Modifier.height(24.dp))

        Text(text = "Shizuku: $shizukuStatus")
        Spacer(Modifier.height(8.dp))
        Button(onClick = onCheck) { Text("Verificar Shizuku") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRequest) { Text("Pedir permissão") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onActivate) { Text("Ativar janelas livres") }

        Spacer(Modifier.height(16.dp))
        logLines.forEach { line ->
            Text(text = line, style = MaterialTheme.typography.bodySmall)
        }
    }
}
