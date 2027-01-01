plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.piprapay.companionplus"
    compileSdk = 37
    compileSdkMinor = 2  // platforms;android-37.2 — required by Miuix icons/core 0.9.5-rc07

    defaultConfig {
        applicationId = "com.piprapay.companionplus"
        minSdk = 26
        targetSdk = 34
        versionCode = 14
        versionName = "0.13.0"
        // App name is a placeholder so the debug build can carry its own label
        // (see buildTypes.debug). Release keeps the default.
        manifestPlaceholders["appName"] = "PipraPay Companion+"
    }

    signingConfigs {
        create("release") {
            // CI injects a stable PKCS12 keystore via env vars (GitHub secrets) so every
            // release build shares one signature and installs as an update.
            val ksFile = System.getenv("KEYSTORE_FILE") ?: return@create
            storeFile = file(ksFile)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
            storeType = "PKCS12"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (System.getenv("KEYSTORE_FILE") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            isMinifyEnabled = false
            // Distinct applicationId + label + version so the debug build installs
            // ALONGSIDE the stable release (separate app, separate data, separate
            // SMS permissions) instead of colliding with it.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders["appName"] = "PipraPay Companion+ (Debug)"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true  // BuildConfig.VERSION_NAME for the User-Agent / login payload
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.work.runtime.ktx)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.datastore.preferences)
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    implementation(libs.zxing.core)
    implementation(libs.miuix.icons.symbol)
    testImplementation(libs.junit)
}
