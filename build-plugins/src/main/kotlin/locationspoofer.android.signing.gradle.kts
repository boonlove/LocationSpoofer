import com.android.build.api.dsl.ApplicationExtension
import java.io.FileInputStream
import java.util.Properties

private fun Project.loadKeystoreProperties(): Properties? {
    val keystorePropertiesFile = File(rootProject.projectDir, "keystore.properties")
    if (!keystorePropertiesFile.exists()) return null
    return Properties().apply {
        try {
            FileInputStream(keystorePropertiesFile).use { load(it) }
        } catch (e: Exception) {
            println("Warning: 无法加载 keystore.properties 文件: ${e.message}")
        }
    }
}

pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension>("android") {
        signingConfigs {
            val properties = loadKeystoreProperties() ?: return@signingConfigs
            val storeFilePath = properties.getProperty("storeFile") ?: return@signingConfigs
            val storePassword = properties.getProperty("storePassword") ?: return@signingConfigs
            val keyAlias = properties.getProperty("keyAlias") ?: return@signingConfigs
            val keyPassword = properties.getProperty("keyPassword") ?: return@signingConfigs
            val storeFile = rootProject.file(storeFilePath).takeIf { it.exists() } ?: return@signingConfigs

            create("release") {
                this.storeFile = storeFile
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
}
