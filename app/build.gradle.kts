import java.net.URL
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

val appVersionName: String = (findProperty("appVersionName") as String?) ?: "0.1"
val appVersionCode: Int = ((findProperty("appVersionCode") as String?) ?: "1").toInt()

android {
    namespace = "com.example.mymandarin"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.mymandarin.v${appVersionName.replace(".", "")}"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
        resValue("string", "app_name", "myMANDARIN v$appVersionName")
        manifestPlaceholders["appLabel"] = "myMANDARIN v$appVersionName"
        ndk { abiFilters += "arm64-v8a" }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    packaging {
        resources {
            // JNA and jna-platform both ship the same license metadata.
            pickFirsts += "META-INF/AL2.0"
            pickFirsts += "META-INF/LGPL2.1"
            // Multiple transitive libraries package the same license text.
            pickFirsts += "META-INF/LICENSE.md"
            pickFirsts += "META-INF/NOTICE.md"
            // Two language-detection dependencies bundle a README at the same archive path.
            pickFirsts += "README.md"
            // Keep both German and English LanguageTool module descriptors in the APK.
            merges += "META-INF/org/languagetool/language-module.properties"

            // This APK targets Android ARM64 only. Drop desktop-only native payloads
            // shipped transitively by JNA, gRPC Netty, and LanguageTool/Hunspell.
            // Keep Android/Linux runtime resources and all language data intact.
            excludes += "META-INF/native/*windows*.dll"
            excludes += "META-INF/native/*osx*.jnilib"
            excludes += "com/sun/jna/darwin-*/**"
            excludes += "com/sun/jna/win32-*/**"
            excludes += "com/sun/jna/platform/win32/**"
            excludes += "darwin-*/**"
            excludes += "win32-*/**"
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }
}

val ggttsAar = layout.buildDirectory.file("downloads/ggtts-v1.1.2-android-arm64.aar")
val downloadGgttsAar by tasks.registering {
    outputs.file(ggttsAar)
    outputs.upToDateWhen { false }
    doLast {
        val target = ggttsAar.get().asFile
        target.parentFile.mkdirs()
        fun sha256(file: java.io.File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
        val expected = "7adad890ba14205da35d9fc11498895aa6c4ee8434d208ba415bc381fe1d6046"
        if (!target.exists() || sha256(target) != expected) {
            target.delete()
            val connection = URL("https://github.com/dandelion-love/ggtts/releases/download/v1.1.2/ggtts-v1.1.2-android-arm64.aar").openConnection()
            connection.connectTimeout = 30_000
            connection.readTimeout = 180_000
            connection.getInputStream().use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        }
        val actual = sha256(target)
        check(actual == expected) { "ggtts AAR SHA-256 mismatch: $actual" }
    }
}

// Keep LanguageTool's Android runtime free of duplicate legacy JAXB/annotation artifacts; retest on CI.
configurations.configureEach {
    exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    exclude(group = "com.sun.xml.bind", module = "jaxb-impl")
    exclude(group = "com.intellij", module = "annotations")
    exclude(group = "javax.activation", module = "javax.activation-api")
}

tasks.matching { it.name.startsWith("preBuild") }.configureEach { dependsOn(downloadGgttsAar) }

configurations.matching {
    it.name.endsWith("UnitTestRuntimeClasspath") || it.name.endsWith("UnitTestCompileClasspath")
}.configureEach {
    exclude(group = "com.microsoft.onnxruntime", module = "onnxruntime-android")
}

dependencies {
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")
    implementation("com.google.code.gson:gson:2.11.0")
    testImplementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.camera:camera-core:1.4.2")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    // Bundled models: OCR remains available offline without a first-run Play Services download.
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:text-recognition-chinese:16.0.1")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation(files(ggttsAar))
    // Offline grammar and spelling suggestions for German and English.
    implementation("org.languagetool:language-de:6.8")
    implementation("org.languagetool:language-en:6.8")
    implementation("com.belerweb:pinyin4j:2.5.1")
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("com.github.houbb:opencc4j:1.14.0")
    implementation("io.coil-kt:coil-compose:2.7.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("androidx.test:core:1.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
