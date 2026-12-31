import java.util.Properties

plugins {
    id("com.android.application")
    // Compose-компилятор обязателен и при built-in Kotlin (AGP 9 сам его не подключает)
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.majestic.benchjitter"
    // Compose 1.12 (BOM 2026.09.00) требует compileSdk 37
    compileSdk = 37

    defaultConfig {
        applicationId = "com.majestic.benchjitter"
        minSdk = 26
        targetSdk = 37
        versionCode = 17
        versionName = "1.5.3"
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("majestic") {
                // Личный ключ пользователя: Majestic.jks (alias Translate).
                // Секреты в keystore.properties (вне репозитория, .gitignore).
                storeFile = file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
                enableV3Signing = true
                enableV4Signing = true
            }
        }
    }

    buildTypes {
        release {
            // Минимизация: R8 + удаление неиспользуемых ресурсов.
            // Подпись: личный ключ (Majestic.jks, alias Translate) через
            // keystore.properties (вне гита); без файла — несигнутый release.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (keystorePropsFile.exists()) signingConfigs.getByName("majestic") else null
        }
    }

    packaging {
        // AGP хранит classes.dex в APK без сжатия; для ручной установки сжатие выгоднее
        dex { useLegacyPackaging = true }
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

// Встроенный Kotlin AGP 9: jvmTarget задаётся через kotlin { compilerOptions { } }
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.tooling.preview)

    testImplementation(libs.junit)
}
