import com.diffplug.gradle.spotless.SpotlessExtension
import com.diffplug.spotless.LineEnding
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.internal.extensions.core.extra
import org.gradle.kotlin.dsl.getByType

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.jetbrains.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.spotless) apply false
}

val libsCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val ktlintVersion = libsCatalog.findLibrary("ktlint-cli").get().get().versionConstraint.requiredVersion
val composeKtlintRules = libsCatalog.findLibrary("compose-ktlint-rules").get().get().let {
    "${it.module.group}:${it.module.name}:${it.versionConstraint.requiredVersion}"
}
allprojects {
    apply(plugin = "com.diffplug.spotless")

    extensions.configure<SpotlessExtension> {
        lineEndings = LineEnding.UNIX

        kotlin {
            target("src/**/*.kt")
            targetExclude("**/build/**", "**/generated/**")
            ktlint(ktlintVersion)
                .customRuleSets(listOf(composeKtlintRules))
                .editorConfigOverride(
                    mapOf(
                        "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
                        "ktlint_compose_modifier-missing-check" to "disabled",
                        "ktlint_compose_compositionlocal-allowlist" to "disabled",
                        "ktlint_compose_mutable-state-param-check" to "disabled",
                        "ktlint_compose_parameter-naming" to "disabled",
                        "ktlint_compose_modifier-naming" to "disabled",
                    ),
                )
        }

        kotlinGradle {
            target(if (project == rootProject) "*.gradle.kts" else "**/*.gradle.kts")
            targetExclude("**/build/**", "**/.gradle/**")
            ktlint(ktlintVersion)
        }
    }
}

val androidApplicationIdOverride = project.findProperty("APP_ID") as String?

extra.apply {
    set("androidMinSdkVersion", 26)
    set("androidTargetSdkVersion", 35)
    set("androidCompileSdkVersion", 37)
    set("androidCompileSdkMinorVersion", 2)
    set("androidNameSpace", "com.vincenthzr.locationspoofer")
    set("androidApplicationId", androidApplicationIdOverride ?: "com.vincenthzr.locationspoofer.fork")
    set("androidVersionName", getVersionName())
    set("androidVersionCode", getVersionCode())
}

fun getGitRef(): String {
    val process = Runtime.getRuntime().exec(
        arrayOf("git", "show-ref", "--verify", "--quiet", "refs/heads/main"),
    )

    return if (process.waitFor() == 0) {
        "main"
    } else {
        "HEAD"
    }
}

fun getGitCommitCount(): Int {
    val ref = getGitRef()
    val process = Runtime.getRuntime().exec(arrayOf("git", "rev-list", "--count", ref))
    return process.inputStream.bufferedReader().use { it.readText().trim().toInt() }
}

fun getGitDescribe(): String {
    val ref = getGitRef()
    val process = Runtime.getRuntime().exec(arrayOf("git", "describe", "--tags", "--abbrev=0", ref))
    val result = process.inputStream.bufferedReader().use { it.readText().trim() }
    return result.ifEmpty { "v1.0.0" }
}

fun getVersionCode(): Int {
    val commitCount = getGitCommitCount()
    return commitCount
}

fun getGitExactTag(): String? {
    val process = Runtime.getRuntime().exec(
        arrayOf("git", "describe", "--tags", "--exact-match", "HEAD"),
    )
    val result = process.inputStream.bufferedReader().use { it.readText().trim() }
    return if (process.waitFor() == 0 && result.isNotEmpty()) result else null
}

fun getGitShortHash(): String {
    val process = Runtime.getRuntime().exec(arrayOf("git", "rev-parse", "--short", "HEAD"))
    return process.inputStream.bufferedReader().use { it.readText().trim() }
}

fun getVersionName(): String {
    getGitExactTag()?.let { return it.removePrefix("v") }
    return "${getGitDescribe().removePrefix("v")}.${getGitShortHash()}"
}
