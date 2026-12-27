plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

val weatherApiKey = providers.environmentVariable("WEATHER_API_KEY").orElse("").get()
val escapedWeatherApiKey = weatherApiKey.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    // Gradle evaluates this file for utility tasks such as wrapper generation.
    // Configure signing only when the complete CI signing environment is present;
    // the release workflow validates all secrets before invoking assembleRelease.
    val releaseStorePath = providers.environmentVariable("RELEASE_STORE_FILE").orNull
    val releaseStorePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
    val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
    val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull
    val releaseSigningConfigured = listOf(
        releaseStorePath,
        releaseStorePassword,
        releaseKeyAlias,
        releaseKeyPassword
    ).all { !it.isNullOrBlank() }

    val remindoStorePath = providers.environmentVariable("REMINDO_STORE_FILE").orNull
    val remindoStorePassword = providers.environmentVariable("REMINDO_STORE_PASSWORD").orNull
    val remindoKeyAlias = providers.environmentVariable("REMINDO_KEY_ALIAS").orNull
    val remindoKeyPassword = providers.environmentVariable("REMINDO_KEY_PASSWORD").orNull
    val remindoDebugSigningConfigured = listOf(
        remindoStorePath, remindoStorePassword, remindoKeyAlias, remindoKeyPassword
    ).all { !it.isNullOrBlank() }

    signingConfigs {
        if (remindoDebugSigningConfigured) {
            create("remindoDebug") {
                storeFile = file(requireNotNull(remindoStorePath))
                storePassword = requireNotNull(remindoStorePassword)
                keyAlias = requireNotNull(remindoKeyAlias)
                keyPassword = requireNotNull(remindoKeyPassword)
            }
        }

        create("release") {
            if (releaseSigningConfigured) {
                storeFile = file(requireNotNull(releaseStorePath))
                storePassword = requireNotNull(releaseStorePassword)
                keyAlias = requireNotNull(releaseKeyAlias)
                keyPassword = requireNotNull(releaseKeyPassword)
            }
        }
    }

    ndkVersion = "27.2.12479018"
    namespace = "com.remindo.app"
    compileSdk = 35

    defaultConfig {
        buildConfigField("String", "WEATHER_API_KEY", "\"$escapedWeatherApiKey\"")
        applicationId = "com.remindo.app"
        minSdk = 26
        targetSdk = 35
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        getByName("debug") {
            buildConfigField("String", "ADMOB_APP_ID", "\"ca-app-pub-3940256099942544~3347511713\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_UNIT_ID", "\"/21775744923/example/interstitial\"")
            buildConfigField("String", "ADMOB_NATIVE_UNIT_ID", "\"/21775744923/example/native\"")
            if (remindoDebugSigningConfigured) {
                signingConfig = signingConfigs.getByName("remindoDebug")
            }
        }

        getByName("release") {
            buildConfigField("String", "ADMOB_APP_ID", "\"ca-app-pub-1810025369075094~5094011471\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_UNIT_ID", "\"ca-app-pub-1810025369075094/6396494019\"")
            buildConfigField("String", "ADMOB_NATIVE_UNIT_ID", "\"ca-app-pub-1810025369075094/5345981275\"")
            if (releaseSigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation("com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.7.0")
    implementation("androidx.core:core-ktx:1.15.0")

    // ONNX Runtime powers the Mithi v1 Edge inference graphs.
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.20.0")

    // Firebase SDKs used by the Parents Care backend.
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-auth")

    // Google Identity Services via Credential Manager, exchanged for Firebase Auth credentials.
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-messaging")

    // Room 2.8.5 with KSP avoids KAPT's Kotlin metadata compatibility limit.
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("androidx.sqlite:sqlite:2.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Native Jetpack Compose application UI.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Native Compose navigation.
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Lifecycle-aware ViewModel and Compose state collection for Phase 3.4.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Local JVM regression tests for pure feature and speech policies.
    testImplementation("junit:junit:4.13.2")

    // Android instrumentation tests for durable storage and legacy migration contracts.
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
