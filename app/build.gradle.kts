//Module

plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.laundrypro"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.laundrypro.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Duplicate kotlin-stdlib classes fix karne ke liye:
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
}