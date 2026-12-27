val androidApplicationIdOverride = project.findProperty("APP_ID") as String?

extra.apply {
    set("androidMinSdkVersion", BuildConfig.MIN_SDK)
    set("androidTargetSdkVersion", BuildConfig.TARGET_SDK)
    set("androidCompileSdkVersion", BuildConfig.COMPILE_SDK)
    set("androidCompileSdkMinorVersion", BuildConfig.COMPILE_SDK_MINOR)
    set("androidNameSpace", BuildConfig.NAMESPACE)
    set("androidApplicationId", androidApplicationIdOverride ?: BuildConfig.DEFAULT_APPLICATION_ID)
    set("androidVersionName", getVersionName())
    set("androidVersionCode", getVersionCode())
}
