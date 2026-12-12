plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.myprivatebrowser"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.myprivatebrowser"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Только современные телефоны, чтобы APK не раздувался.
        // Для эмулятора x86_64 добавьте "x86_64".
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.1")
    // Сверьте последнюю версию: https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview-omni/
    implementation("org.mozilla.geckoview:geckoview-omni:157.0.20260924084938")
} 
