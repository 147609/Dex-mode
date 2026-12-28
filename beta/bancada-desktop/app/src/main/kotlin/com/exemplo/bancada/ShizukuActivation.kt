package com.exemplo.bancada

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import rikka.shizuku.Shizuku

object ShizukuActivation {

    const val PERMISSION_REQUEST_CODE = 1001

    // Comandos para ligar as janelas livres. Os nomes das chaves podem variar
    // por versão do Android e por fabricante. Confirme o resultado no log do app.
    val FREEFORM_COMMANDS = listOf(
        "settings put global enable_freeform_support 1",
        "settings put global force_resizable_activities 1",
    )

    fun isBinderAlive(): Boolean = Shizuku.pingBinder()

    fun hasPermission(): Boolean =
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    fun requestPermission() {
        Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
    }

    fun bind(
        context: Context,
        onConnected: (IPrivilegedService) -> Unit,
        onFailed: (String) -> Unit
    ) {
        val args = Shizuku.UserServiceArgs(
            ComponentName(context.packageName, PrivilegedService::class.java.name)
        )
            .processNameSuffix("privileged")
            .debuggable(BuildConfig.DEBUG)
            .version(1)

        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                if (binder != null && binder.pingBinder()) {
                    onConnected(IPrivilegedService.Stub.asInterface(binder))
                } else {
                    onFailed("o serviço privilegiado não respondeu")
                }
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                onFailed("o serviço privilegiado foi desconectado")
            }
        }

        Shizuku.bindUserService(args, connection)
    }

    // Chamar fora da thread principal: cada chamada atravessa IPC.
    fun applyFreeform(service: IPrivilegedService): List<String> =
        FREEFORM_COMMANDS.map { cmd -> "$cmd\n-> ${service.runCommand(cmd)}" }
}
