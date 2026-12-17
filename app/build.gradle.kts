plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.thakaan"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.thakaan"
        // Android 8.0 and up, so the budget phones delivery riders carry can install it. Newer APIs are behind version checks.
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
        // 64-bit and 32-bit ARM: many low-cost phones still run a 32-bit Android.
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }
    packaging {
        // QNN loads its skel libraries from nativeLibraryDir by path, so they must be extracted, not memory-mapped from the APK.
        // (The libraries are still stored compressed in the APK, so the download stays as small as it can be.)
        jniLibs { useLegacyPackaging = true }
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
    kotlinOptions {
        jvmTarget = "17"
        // The on-device language model library is built with a newer Kotlin; its classes are read, not recompiled.
        freeCompilerArgs += "-Xskip-metadata-version-check"
    }
    buildFeatures {
        compose = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    ndkVersion = "26.1.10909125"
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.05.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    // Small on-device models: LiteRT, on the NPU (QNN) or the GPU when the phone has them (arm64, Android 13+; see inference/ModelHost),
    // and always able to fall back to the CPU, so they work the same on any phone.
    implementation("com.google.ai.edge.litert:litert:1.4.0")
    implementation("com.google.ai.edge.litert:litert-gpu:1.4.0")
    implementation("com.qualcomm.qti:qnn-runtime:2.51.0")
    implementation("com.qualcomm.qti:qnn-litert-delegate:2.51.0")
    // Face landmarks and blendshapes for the optional face checks (#31); the model file is a local asset, no network at run time.
    implementation("com.google.mediapipe:tasks-vision:0.10.21")
    // Gemma 4 E2B phrasing (#57) on the GPU; the .litertlm file is pushed to the phone, never bundled or downloaded at run time.
    implementation("com.google.ai.edge.litertlm:litertlm-android:0.18.0")
    // Offline digit recogniser for the speech code (#34); small models are pushed to the phone, nothing is downloaded at run time.
    implementation("com.alphacephei:vosk-android:0.3.75")
    // Optional watch companion (wear/): messages over the phone-to-watch Bluetooth link only; unused unless turned on.
    implementation("com.google.android.gms:play-services-wearable:19.0.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250107")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}

