package com.exemplo.bancada.device

// Variante Galaxy A05, A05s e A05 Core.
// Menos memória: limite de janelas menor e modo de memória reduzida ligado.
// Valores de partida, não confirmados em aparelho. Ajuste após testes.
object DeviceConfig {
    const val PROFILE_NAME = "Galaxy A05 / A05s / A05 Core"
    const val MAX_WINDOWS = 2
    const val MIN_WINDOW_WIDTH_DP = 360
    const val MIN_WINDOW_HEIGHT_DP = 240
    const val LOW_MEMORY_MODE = true
}
