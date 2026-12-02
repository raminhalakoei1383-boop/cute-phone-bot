plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.cutebot"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.cutebot"
        minSdk = 26
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"
    }

    // Fixed debug key so every build has the same signature and can update older builds.
    signingConfigs {
        getByName("debug") {
            storeFile = file("../ci/cutebot-debug.p12")
            storePassword = "cutebot123"
            keyAlias = "cutebot"
            keyPassword = "cutebot123"
            storeType = "pkcs12"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
