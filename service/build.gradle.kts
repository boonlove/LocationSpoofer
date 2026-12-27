plugins {
    alias(libs.plugins.locationspoofer.library)
    alias(libs.plugins.jetbrains.kotlin.compose)
}

val androidNameSpace = rootProject.extra["androidNameSpace"] as String
val androidApplicationId = rootProject.extra["androidApplicationId"] as String

android {
    namespace = "$androidNameSpace.service"

    defaultConfig {
        // service 本身不区分模拟方案，只是依赖了带 scheme 维度的 :core-data；
        // 最终打进 APK 的 core-data 变体由 :app 的 flavor 决定，这里只影响编译期解析
        missingDimensionStrategy("scheme", "scoped")

        manifestPlaceholders["APPLICATION_ID"] = androidApplicationId
        buildConfigField("String", "APPLICATION_ID", "\"${androidApplicationId}\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core-data"))

    implementation(libs.koin.android)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
}
