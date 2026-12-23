package com.vincenthzr.locationspoofer.data.model.extensions

import com.vincenthzr.locationspoofer.data.model.MapEngine

/**
 * 解析当前实际使用的地图引擎。
 *
 * AUTO 模式按语言环境决定优先级：
 * - 中文环境：高德 → 百度 → 谷歌
 * - 其他语言：谷歌 → 高德 → 百度
 * 优先返回已配置 API Key 的引擎；均未配置时返回该顺序的第一个引擎。
 */
fun MapEngine.activeEngine(
    isDomesticEnvironment: Boolean,
    amapApiKey: String = "",
    baiduApiKey: String = "",
    googleApiKey: String = "",
): MapEngine = when (this) {
    MapEngine.AMAP, MapEngine.BAIDU, MapEngine.GOOGLE -> this

    MapEngine.AUTO -> {
        val priority = if (isDomesticEnvironment) {
            listOf(MapEngine.AMAP, MapEngine.BAIDU, MapEngine.GOOGLE)
        } else {
            listOf(MapEngine.GOOGLE, MapEngine.AMAP, MapEngine.BAIDU)
        }
        priority.firstOrNull { engine ->
            when (engine) {
                MapEngine.AMAP -> amapApiKey.isNotBlank()
                MapEngine.BAIDU -> baiduApiKey.isNotBlank()
                MapEngine.GOOGLE -> googleApiKey.isNotBlank()
                MapEngine.AUTO -> false
            }
        } ?: priority.first()
    }
}
