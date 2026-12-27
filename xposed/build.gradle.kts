plugins {
    alias(libs.plugins.locationspoofer.library)
}

val androidNameSpace = rootProject.extra["androidNameSpace"] as String
val androidApplicationId = rootProject.extra["androidApplicationId"] as String

android {
    namespace = "$androidNameSpace.xposed"

    defaultConfig {
        buildConfigField("String", "APPLICATION_ID", "\"${androidApplicationId}\"")
    }

    // 与 app/build.gradle.kts 中的 scheme 维度保持一致。
    // META-INF/xposed/scope.list 按 flavor 放在 src/scoped/resources 与 src/global/resources 下。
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

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core-geo"))
    compileOnly(libs.xposed.api)

    testImplementation(libs.junit)
    testImplementation(libs.org.json)
}
