import java.io.File
import java.net.URL
import java.net.HttpURLConnection
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

val weatherApiKey = providers.environmentVariable("WEATHER_API_KEY").orElse("").get()
val escapedWeatherApiKey = weatherApiKey.replace("\\", "\\\\").replace("\"", "\\\"")

private val mithiEdgeBuildAssets = listOf(
    Triple("config.json", 3787L, "7454ea366ab9e58a5d671a64f063df28657206199c493fc8c90c5d662ab90dcf"),
    Triple("onnx/bert.onnx.gz", 10513200L, "163c4b569cfa1c28bcd04a6a1f97a03906292c2f1d7781936b4b9334f7d9f35c"),
    Triple("onnx/decoder.onnx.gz", 17829547L, "d6639c04b9a9c960d5b8af1158987bf3899d08ab99614b65ec7db81496e8d7b8"),
    Triple("onnx/depth.bin.gz", 1032156L, "64553d52166a79379f9f09f34f6536277bef0bbe9cf72607f7c699ce92a19a66"),
    Triple("onnx/depth.json", 8616L, "c60daf21acbe9c3ba2f6fa6288d1aa763eaf82354e6dcec79a4a0f21afbee4ca"),
    Triple("onnx/mithi.json", 832L, "912c4e690a6c85e68ac2ccc934e282e7162a373ee765707f6618cd39dd76f276"),
    Triple("onnx/old2new.npy.gz", 247546L, "6f4f5b925eecd742de74571f608ff9a3390c89cae0af30aa378190b04d317855"),
    Triple("onnx/reader.onnx.gz", 2474726L, "27d8b298d8cf781d1b408bcd92a124819d41b07be5d1b1aed7a730b8a022035a"),
    Triple("onnx/spiece.model.gz", 2238533L, "9c56eb78e7e3e7a1a6e9158b201538adc01b8805ed8441b1abfe2943daa95081"),
    Triple("onnx/voices.json", 26751L, "9511b76a336483848a0ea1964c8d02610f685805b3b0edf27eac398690812c08"),
    Triple("onnx/writer_kv.onnx.gz", 2824544L, "224023d18da48907ab1198b827798de31d442da1a8e1d05db78c012a0fe6cb8f"),
    Triple("onnx/writer_mem.onnx.gz", 384181L, "f293561b49c6fac73cdf08e83397fc4d6b00a8a05b1d84104a7dac00f8c5416d")
)

val downloadMithiEdgeAssets by tasks.registering {
    val assetRoot = layout.projectDirectory.dir("src/main/assets/mithi-v1-edge")
    outputs.dir(assetRoot)
    outputs.upToDateWhen { false }
    doLast {
        val root = assetRoot.asFile
        val baseUrl = "https://huggingface.co/Oomni/mithi-v1-edge/resolve/7daa03162a35644293950c8db367d9690e9552ee/"
        for ((relativePath, expectedBytes, expectedSha) in mithiEdgeBuildAssets) {
            val target = File(root, relativePath)
            target.parentFile?.mkdirs()
            val valid = target.isFile && target.length() == expectedBytes &&
                target.inputStream().buffered().use { input ->
                    val digest = MessageDigest.getInstance("SHA-256")
                    val buffer = ByteArray(65536)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                    digest.digest().joinToString("") { "%02x".format(it) } == expectedSha
                }
            if (valid) continue
            val temporary = File(target.parentFile, target.name + ".part")
            temporary.delete()
            val connection = URL(baseUrl + relativePath).openConnection().apply {
                connectTimeout = 30000
                readTimeout = 120000
            }
            try {
                connection.getInputStream().use { input ->
                    temporary.outputStream().buffered().use { output -> input.copyTo(output) }
                }
                check(temporary.length() == expectedBytes) { "Mithi asset length mismatch: $relativePath" }
                val digest = MessageDigest.getInstance("SHA-256")
                temporary.inputStream().buffered().use { input ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                }
                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                check(actualSha == expectedSha) { "Mithi asset SHA-256 mismatch: $relativePath" }
                check(temporary.renameTo(target)) { "Could not stage Mithi asset: $relativePath" }
            } finally {
                temporary.delete()
                (connection as? HttpURLConnection)?.disconnect()
            }
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(downloadMithiEdgeAssets)
}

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

    androidResources {
        // Preserve the compressed Mithi pack bytes and .gz asset names; the runtime verifies
        // the pinned compressed SHA-256 values before expanding ONNX graphs into cache.
        noCompress += "gz"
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
