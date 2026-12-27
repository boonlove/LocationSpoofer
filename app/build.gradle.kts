@file:Suppress("DEPRECATION")

plugins {
    alias(libs.plugins.locationspoofer.application)
    alias(libs.plugins.locationspoofer.signing)
    alias(libs.plugins.jetbrains.kotlin.compose)
}

val androidNameSpace = rootProject.extra["androidNameSpace"] as String
val androidApplicationId = rootProject.extra["androidApplicationId"] as String
val androidVersionName = rootProject.extra["androidVersionName"] as String
val androidVersionCode = rootProject.extra["androidVersionCode"] as Int

android {
    namespace = androidNameSpace

    splits {
        abi {
            isEnable = true // 启用 ABI 拆分
            reset() // 清除默认配置
            include("arm64-v8a") // 只生成 arm64-v8a 架构
            isUniversalApk = false // 不生成通用 APK
        }
    }

    defaultConfig {
        applicationId = androidApplicationId
        testInstrumentationRunner = "$androidNameSpace.SystemFilesInstrumentation"
        versionCode = androidVersionCode
        versionName = androidVersionName

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // 模拟方案维度：scoped = 在 LSPosed 作用域里的目标 App 进程内 Hook；global = Hook system_server 等系统进程，对全设备生效。
    // app / app-ui / core-data / xposed 四个模块必须声明完全相同的维度与 flavor，否则变体无法对齐。
    flavorDimensions += "scheme"
    productFlavors {
        create("scoped") {
            dimension = "scheme"
            buildConfigField("boolean", "GLOBAL_SCHEME", "false")
        }
        create("global") {
            dimension = "scheme"
            buildConfigField("boolean", "GLOBAL_SCHEME", "true")
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xskip-metadata-version-check",
        )
    }
}

base {
    archivesName.set(
        "LocationSpoofer-v$androidVersionName-$androidVersionCode",
    )
}

dependencies {
    implementation(project(":core-geo"))
    implementation(project(":core-data"))
    implementation(project(":service"))
    implementation(project(":app-ui"))
    // 纯打包依赖：:app 不直接调用 :xposed 的代码，只是需要把它的产物
    // （LocationHooker 及 META-INF/xposed/* 资源）一起打进最终 APK，供 LSPosed 扫描加载。
    implementation(project(":xposed"))

    implementation(libs.xposed.service)
    implementation(libs.koin.androidx.compose)
    implementation(libs.amap.map)
    implementation(libs.amap.search)
    implementation(libs.baidu.map)
    implementation(libs.google.places)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigationevent.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.miuix.ui)
    implementation(libs.miuix.blur)

    debugImplementation(libs.androidx.ui.tooling)
    androidTestImplementation(libs.room.runtime)
    androidTestImplementation(libs.room.ktx)
}
