@file:Suppress("DEPRECATION")
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.jetbrains.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

val androidMinSdkVersion: Int by rootProject.extra
val androidTargetSdkVersion: Int by rootProject.extra
val androidCompileSdkVersion: Int by rootProject.extra
val androidApplicationId: String by rootProject.extra
val androidVersionName: String by rootProject.extra
val androidVersionCode: Int by rootProject.extra

android {
    namespace = "com.suseoaa.locationspoofer"
    compileSdk = androidCompileSdkVersion

    fun getLocalConfig(key: String): String? {
        val localYml = file("../local.yml")
        if (localYml.exists()) {
            val line = localYml.readLines().find { it.startsWith("$key:") }
            if (line != null) {
                return line.substringAfter(":").trim().removeSurrounding("\"")
                    .removeSurrounding("'")
            }
        }
        return null
    }

    val googleMapsApiKey =
        System.getenv("GOOGLE_MAPS_API_KEY") ?: getLocalConfig("GOOGLE_MAPS_API_KEY") ?: ""
    val amapApiKey = System.getenv("AMAP_API_KEY") ?: getLocalConfig("AMAP_API_KEY") ?: ""
    val baiduMapApiKey = System.getenv("BAIDU_MAP_API_KEY") ?: getLocalConfig("BAIDU_MAP_API_KEY") ?: ""

    fun getSigningConfig(key: String): String? {
        val properties = Properties()
        val keystorePropertiesFile = rootProject.file("keystore.properties")
        if (keystorePropertiesFile.exists()) {
            try {
                properties.load(keystorePropertiesFile.inputStream())
                return properties.getProperty(key)
            } catch (e: Exception) {
                println("Warning: 无法加载 keystore.properties 文件: ${e.message}")
            }
        }
        return null
    }

    splits {
        abi {
            isEnable = true           // 启用 ABI 拆分
            reset()                   // 清除默认配置
            include("arm64-v8a")      // 只生成 arm64-v8a 架构
            isUniversalApk = false    // 不生成通用 APK
        }
    }

    defaultConfig {
        applicationId = androidApplicationId
        minSdk = androidMinSdkVersion
        targetSdk = androidTargetSdkVersion
        versionCode = androidVersionCode
        versionName = androidVersionName

        vectorDrawables {
            useSupportLibrary = true
        }

        manifestPlaceholders["googleMapsApiKey"] = googleMapsApiKey
        manifestPlaceholders["amapApiKey"] = amapApiKey
        manifestPlaceholders["baiduMapApiKey"] = baiduMapApiKey

        buildConfigField("String", "GOOGLE_MAPS_API_KEY", "\"$googleMapsApiKey\"")
    }

    signingConfigs {
        val storeFilePath = getSigningConfig("storeFile").toString()
        val storePassword = getSigningConfig("storePassword")
        val keyAlias = getSigningConfig("keyAlias")
        val keyPassword = getSigningConfig("keyPassword")
        val hasSigning = rootProject.file(storeFilePath).exists() && storePassword != null && keyAlias != null && keyPassword != null
        if (hasSigning) {
            create("release") {
                this.storeFile = rootProject.file(storeFilePath)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
				enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = false
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.findByName("release")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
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
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-Xskip-metadata-version-check",
            "-opt-in=kotlinx.serialization.InternalSerializationApi"
        )
    }
}

base {
    archivesName.set(
        "LocationSpoofer_v${androidVersionName}_${androidVersionCode}"
    )
}

dependencies {
    compileOnly(libs.xposed.api)
    implementation(libs.xposed.service)
    implementation(libs.koin.androidx.compose)
    implementation(libs.amap.map)
    implementation(libs.amap.search)
    implementation(libs.baidu.map)
    implementation(libs.baidu.location)
    implementation(libs.baidu.search)
    implementation(libs.google.maps)
    implementation(libs.google.places)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.play.services.location)
    implementation(libs.okhttp)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // Room (KSP)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.miuix.ui)
    implementation(libs.miuix.blur)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
    // 真实的 org.json 实现：Android 平台 jar 里的 org.json 是桩实现，
    // 方法体直接抛 "not mocked"，测试用的类路径顺序会让这个真实依赖优先生效。
    testImplementation(libs.org.json)
}
