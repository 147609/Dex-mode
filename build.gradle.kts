plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.exemplo.bancada"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.exemplo.bancada"
        minSdk = 30            // Android 11 ou superior
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
    }

    // Três variantes: genérica, Galaxy A32 (4G/5G) e Galaxy A05 (A05 / A05s / A05 Core).
    // Cada uma tem seu próprio DeviceConfig.kt em src/<flavor>/kotlin.
    flavorDimensions += "device"
    productFlavors {
        create("generic") {
            dimension = "device"
            applicationIdSuffix = ".generic"
            versionNameSuffix = "-generic"
        }
        create("a32") {
            dimension = "device"
            applicationIdSuffix = ".a32"
            versionNameSuffix = "-a32"
        }
        create("a05") {
            dimension = "device"
            applicationIdSuffix = ".a05"
            versionNameSuffix = "-a05"
        }
    }

    // Assinatura de release: só é usada se as variáveis de ambiente existirem (no CI, via secrets).
    signingConfigs {
        create("release") {
            if (System.getenv("KEYSTORE_PATH") != null) {
                storeFile = file(System.getenv("KEYSTORE_PATH"))
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (System.getenv("KEYSTORE_PATH") != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.00")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.material3:material3")
}
