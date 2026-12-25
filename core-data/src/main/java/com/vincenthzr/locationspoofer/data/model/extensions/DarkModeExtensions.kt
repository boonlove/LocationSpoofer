package com.vincenthzr.locationspoofer.data.model.extensions

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.vincenthzr.locationspoofer.data.model.DarkMode

/** 当前深色模式设置下是否应使用深色主题 */
@Composable
fun DarkMode.isDark(): Boolean = when (this) {
    DarkMode.DARK -> true
    DarkMode.LIGHT -> false
    DarkMode.SYSTEM -> isSystemInDarkTheme()
}
