import org.gradle.api.Project

object BuildConfig {
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 2
    const val TARGET_SDK = 35
    const val MIN_SDK = 26
    const val JDK_VERSION = 25

    const val NAMESPACE = "com.vincenthzr.locationspoofer"
    const val DEFAULT_APPLICATION_ID = "com.vincenthzr.locationspoofer.fork"

    const val VERSION_NAME = "v1.0.0"
    const val VERSION_CODE = 1
}

fun Project.getVersionName(): String {
    getGitExactTag()?.let { return it.removePrefix("v") }
    return "${getGitDescribe().removePrefix("v")}.${getGitShortHash()}"
}

fun Project.getVersionCode(): Int = getGitCommitCount()

private fun Project.getGitRef(): String {
    val mainRef = try {
        providers.exec {
            commandLine("git", "rev-parse", "--verify", "--quiet", "refs/heads/main")
            isIgnoreExitValue = true
        }.standardOutput.asText.get().trim()
    } catch (_: Exception) {
        ""
    }
    return if (mainRef.isNotEmpty()) "main" else "HEAD"
}

private fun Project.getGitCommitCount(): Int = try {
    val ref = getGitRef()
    providers.exec {
        commandLine("git", "rev-list", "--count", ref)
    }.standardOutput.asText.get().trim().toInt()
} catch (_: Exception) {
    BuildConfig.VERSION_CODE
}

private fun Project.getGitDescribe(): String = try {
    val ref = getGitRef()
    providers.exec {
        commandLine("git", "describe", "--tags", "--abbrev=0", ref)
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().ifEmpty { BuildConfig.VERSION_NAME }
} catch (_: Exception) {
    BuildConfig.VERSION_NAME
}

private fun Project.getGitExactTag(): String? = try {
    providers.exec {
        commandLine("git", "describe", "--tags", "--exact-match", "HEAD")
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().ifEmpty { null }
} catch (_: Exception) {
    null
}

private fun Project.getGitShortHash(): String = try {
    providers.exec {
        commandLine("git", "rev-parse", "--short=7", "HEAD")
    }.standardOutput.asText.get().trim()
} catch (_: Exception) {
    "unknown"
}
