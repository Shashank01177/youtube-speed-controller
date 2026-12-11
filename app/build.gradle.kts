plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.shashank.youtubespeedcontroller"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.shashank.youtubespeedcontroller"
        minSdk = 21
        targetSdk = 34
        versionCode = 11
        versionName = "1.0.10"
    }

    signingConfigs {
        create("release") {
            storeFile = file("../release.p12")
            storeType = "PKCS12"
            storePassword = "speedcontroller"
            keyAlias = "speedcontroller"
            keyPassword = "speedcontroller"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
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
