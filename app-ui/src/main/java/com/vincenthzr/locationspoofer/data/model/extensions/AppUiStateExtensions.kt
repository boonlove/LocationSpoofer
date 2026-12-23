package com.vincenthzr.locationspoofer.data.model.extensions

import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.data.model.MapEngine
import com.vincenthzr.locationspoofer.data.model.extensions.activeEngine

fun AppState.isMissingApiKeyFor(
    mapEngine: MapEngine,
    isDomesticEnvironment: Boolean,
): Boolean = when (
    mapEngine.activeEngine(
        isDomesticEnvironment = isDomesticEnvironment,
        amapApiKey = amapApiKey,
        baiduApiKey = baiduApiKey,
        googleApiKey = googleApiKey,
    )
) {
    MapEngine.AMAP -> amapApiKey.isBlank()
    MapEngine.BAIDU -> baiduApiKey.isBlank()
    MapEngine.GOOGLE -> googleApiKey.isBlank()
    MapEngine.AUTO -> false
}
