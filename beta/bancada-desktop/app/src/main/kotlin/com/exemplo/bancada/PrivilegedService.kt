package com.exemplo.bancada

import kotlin.system.exitProcess

// Roda dentro do processo criado pelo Shizuku.
// Os comandos herdam os privilégios do shell, que são maiores que os do app comum.
class PrivilegedService : IPrivilegedService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun runCommand(command: String?): String {
        val cmd = command ?: return "comando vazio"
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
            val stdout = process.inputStream.bufferedReader().readText()
            val stderr = process.errorStream.bufferedReader().readText()
            val code = process.waitFor()
            "exit=$code\n$stdout$stderr".trim()
        } catch (e: Exception) {
            "erro: ${e.message}"
        }
    }
}
