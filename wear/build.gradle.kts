plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Optional watch companion. The phone app never needs it (invariant 1: phone only); when a worker already wears a Wear OS
// watch, it adds a continuous wrist pulse and a second fall signal, both over the phone-to-watch Bluetooth link only.
android {
    namespace = "com.thakaan.wear"
    compileSdk = 36

    defaultConfig {
        // Must match the phone app's id (and signing key) for the watch-to-phone message link to connect.
        applicationId = "com.thakaan"
        minSdk = 30 // Wear OS 3 and later
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("com.google.android.gms:play-services-wearable:19.0.0")
    testImplementation("junit:junit:4.13.2")
}
