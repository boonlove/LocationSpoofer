import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.jetbrains.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

val androidMinSdkVersion = rootProject.extra["androidMinSdkVersion"] as Int
val androidCompileSdkVersion = rootProject.extra["androidCompileSdkVersion"] as Int
val androidCompileSdkMinorVersion = rootProject.extra["androidCompileSdkMinorVersion"] as Int
val androidNameSpace = rootProject.extra["androidNameSpace"] as String
val androidApplicationId = rootProject.extra["androidApplicationId"] as String

android {
    namespace = "$androidNameSpace.data"
    compileSdk = androidCompileSdkVersion
    compileSdkMinor = androidCompileSdkMinorVersion

    defaultConfig {
        minSdk = androidMinSdkVersion

        buildConfigField("String", "APPLICATION_ID", "\"${androidApplicationId}\"")
    }

    // 与 app/build.gradle.kts 中的 scheme 维度保持一致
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-opt-in=kotlinx.serialization.InternalSerializationApi",
        )
    }
}

dependencies {
    implementation(project(":core-geo"))

    implementation(libs.xposed.service)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.foundation)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
}
