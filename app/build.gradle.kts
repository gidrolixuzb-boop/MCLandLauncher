plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.mcland.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mcland.launcher"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Configurable Google Drive runtime manifest URL (override via -PdriveManifestUrl=...)
        val driveManifestUrl = (project.findProperty("driveManifestUrl") as String?)
            ?: "https://drive.google.com/uc?export=download&id=1skBU4OhjT7cbA7Y0wS85h-muhe01QRNV"
        buildConfigField("String", "DRIVE_MANIFEST_URL", "\"$driveManifestUrl\"")
        buildConfigField("String", "APP_CHANNEL", "\"MCLand-SelfContained\"")

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    val releaseStorePath = System.getenv("MCLAND_KEYSTORE_PATH")
        ?: (project.findProperty("mclandKeystorePath") as String?)
    val releaseStorePassword = System.getenv("MCLAND_KEYSTORE_PASSWORD")
        ?: (project.findProperty("mclandKeystorePassword") as String?)
    val releaseKeyAlias = System.getenv("MCLAND_KEY_ALIAS")
        ?: (project.findProperty("mclandKeyAlias") as String?)
    val releaseKeyPassword = System.getenv("MCLAND_KEY_PASSWORD")
        ?: (project.findProperty("mclandKeyPassword") as String?)
    val hasCustomReleaseKey = !releaseStorePath.isNullOrBlank() &&
        file(releaseStorePath).exists() &&
        !releaseStorePassword.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()

    signingConfigs {
        getByName("debug") {
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = false
        }
        create("releaseSigning") {
            if (hasCustomReleaseKey) {
                storeFile = file(releaseStorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            } else {
                val fallbackDebug = getByName("debug")
                storeFile = fallbackDebug.storeFile
                storePassword = fallbackDebug.storePassword
                keyAlias = fallbackDebug.keyAlias
                keyPassword = fallbackDebug.keyPassword
            }
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = false
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("releaseSigning")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs {
            // Avoids 16KB/4KB uncompressed native lib alignment failures on Android 15/16 installers
            useLegacyPackaging = true
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    applicationVariants.all {
        val variant = this
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            output.outputFileName = if (variant.buildType.name == "release") {
                "MCLandLauncher.apk"
            } else {
                "MCLandLauncher-debug.apk"
            }
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
