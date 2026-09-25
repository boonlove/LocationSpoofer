import org.gradle.internal.extensions.core.extra

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    alias(libs.plugins.jetbrains.kotlin.compose) apply false
    alias(libs.plugins.jetbrains.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

extra.apply {
    set("androidMinSdkVersion", 26)
    set("androidTargetSdkVersion", 35)
    set("androidCompileSdkVersion", 37)
    set("androidNameSpace", "com.vincenthzr.locationspoofer")
    set("androidApplicationId", "com.vincenthzr.locationspoofer.fork")
    set("androidVersionName", getVersionName())
    set("androidVersionCode", getVersionCode())
}

fun getGitRef(): String {
    val process = Runtime.getRuntime().exec(
        arrayOf("git", "show-ref", "--verify", "--quiet", "refs/heads/main")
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
        arrayOf("git", "describe", "--tags", "--exact-match", "HEAD")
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
