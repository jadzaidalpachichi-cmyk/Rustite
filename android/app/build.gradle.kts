plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.rustite"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.rustite.browser"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0-browser"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.10.1")
}
