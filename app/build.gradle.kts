plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.cocinafacil"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.cocinafacil"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        viewBinding = true
    }

    // Soluciona errores de anotaciones Kotlin
    kotlinOptions {
        jvmTarget = "1.8"
    }


    dependencies {
        implementation("androidx.core:core-ktx:1.10.1")
        implementation("androidx.appcompat:appcompat:1.6.1")
        implementation("com.google.android.material:material:1.9.0")
        implementation("androidx.constraintlayout:constraintlayout:2.1.4")
        implementation("com.google.code.gson:gson:2.10.1")
        implementation("com.tbuonomo:dotsindicator:4.3")
        implementation("com.google.firebase:firebase-firestore-ktx:24.10.3")
        implementation("com.google.firebase:firebase-auth-ktx:22.3.1")
        implementation("com.google.android.gms:play-services-auth:21.0.0")
        implementation("com.google.firebase:firebase-storage-ktx:20.3.0")
        implementation("com.tbuonomo:dotsindicator:4.2")
        implementation("com.squareup.okhttp3:okhttp:4.9.3")

        // Room
        implementation("androidx.room:room-runtime:2.6.1")
        kapt("androidx.room:room-compiler:2.6.1")
        implementation("androidx.room:room-ktx:2.6.1")

        // Lifecycle
        implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")
        implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")

        // Glide
        implementation("com.github.bumptech.glide:glide:4.16.0")
        kapt("com.github.bumptech.glide:compiler:4.16.0")

        // Kotlin Coroutines
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    }
}

kapt {
    correctErrorTypes = true
    showProcessorStats = true
    mapDiagnosticLocations = true
}
