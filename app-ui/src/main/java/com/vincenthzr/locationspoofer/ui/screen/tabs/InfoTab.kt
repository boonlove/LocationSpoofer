package com.vincenthzr.locationspoofer.ui.screen.tabs

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.os.LocaleListCompat
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.data.model.DarkMode
import com.vincenthzr.locationspoofer.data.model.MapEngine
import com.vincenthzr.locationspoofer.data.model.extensions.isDark
import com.vincenthzr.locationspoofer.progress.AdaptationProgress
import com.vincenthzr.locationspoofer.progress.AdaptationProgressSource
import com.vincenthzr.locationspoofer.ui.BuildConfig
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.screen.FooterLinks
import com.vincenthzr.locationspoofer.ui.screen.SYSTEM_LANGUAGE_CODE
import com.vincenthzr.locationspoofer.ui.screen.UpdateCheckCard
import com.vincenthzr.locationspoofer.ui.screen.getLanguagesList
import com.vincenthzr.locationspoofer.ui.screen.isNewerVersion
import com.vincenthzr.locationspoofer.ui.theme.AccentBlue
import com.vincenthzr.locationspoofer.ui.theme.AccentGreen
import com.vincenthzr.locationspoofer.ui.theme.AccentOrange
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.noRippleClickable
import com.vincenthzr.locationspoofer.vendor.VendorProfile
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.UpdateUiState
import com.vincenthzr.locationspoofer.viewmodel.getSavedLanguage
import com.vincenthzr.locationspoofer.viewmodel.setDarkMode
import com.vincenthzr.locationspoofer.viewmodel.setLanguage
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.popup.WindowDropdownPopup

@Composable
fun InfoTab(
    viewModel: MainViewModel,
    uiState: AppState,
    updateUiState: UpdateUiState? = null,
    tabBarHeight: Dp = 90.dp,
    onNavigateToUpdate: () -> Unit = {},
    onNavigateToScreenScale: () -> Unit = {},
    onNavigateToMapEngine: () -> Unit = {},
    onNavigateToRootDiagnostics: () -> Unit = {},
    onNavigateToVendorScheme: () -> Unit = {},
    onNavigateToMotionRealism: () -> Unit = {},
    onNavigateToBackgroundKeepAlive: () -> Unit = {},
    onNavigateToEnvTokens: () -> Unit = {},
) {
    val isDark = uiState.darkMode.isDark()

    val currentVersion = BuildConfig.VERSION_NAME
    val targetReleases = remember(updateUiState?.releases, uiState.checkBetaUpdates) {
        val list = updateUiState?.releases ?: emptyList()
        if (uiState.checkBetaUpdates) list else list.filter { !it.isPrerelease }
    }
    val latestRelease = targetReleases.firstOrNull()
    val hasNewVersion = remember(targetReleases) {
        latestRelease != null && isNewerVersion(latestRelease.versionName, currentVersion)
    }

    // 语言下拉选项：顺序与下拉列表一致，用于 index 映射
    val savedLangCode = viewModel.getSavedLanguage()
    val langList = getLanguagesList(savedLangCode)
    val languageLabels = langList.map { it.nativeName }
    val languageSelectedIndex = langList.indexOfFirst { it.code == savedLangCode }.coerceAtLeast(0)

    // 暗色模式下拉选项：顺序与下拉列表一致，用于 index 映射
    val darkModeOptions = remember {
        listOf(
            DarkMode.SYSTEM to R.string.dark_mode_system,
            DarkMode.LIGHT to R.string.dark_mode_light,
            DarkMode.DARK to R.string.dark_mode_dark,
        )
    }
    val darkModeLabels = darkModeOptions.map { (_, titleRes) -> stringResource(titleRes) }
    val darkModeSelectedIndex = darkModeOptions.indexOfFirst { it.first == uiState.darkMode }.coerceAtLeast(0)

    // 本机在适配进度表里的状态（只读本地缓存 / 内置文档，不联网），非全局方案不依赖系统适配，不显示
    val progressContext = LocalContext.current
    val statusVerified = stringResource(R.string.progress_status_verified)
    val statusPartial = stringResource(R.string.progress_status_partial)
    val statusBroken = stringResource(R.string.progress_status_broken)
    val statusUnverified = stringResource(R.string.progress_status_unverified)
    val adaptationStatusChip = remember {
        if (!BuildConfig.GLOBAL_SCHEME) return@remember null
        val markdown = AdaptationProgressSource(progressContext).local().markdown
        val family = VendorProfile.current.family
        when (AdaptationProgress.findGlobalSystem(markdown, family.progressKeywords)?.status) {
            AdaptationProgress.Status.VERIFIED -> statusVerified
            AdaptationProgress.Status.PARTIAL -> statusPartial
            AdaptationProgress.Status.BROKEN -> statusBroken
            else -> statusUnverified
        }
    }

    val realismLevelNames = listOf(
        stringResource(R.string.realism_level_off),
        stringResource(R.string.realism_level_low),
        stringResource(R.string.realism_level_medium),
        stringResource(R.string.realism_level_high),
    )
    val currentRealismLevelName = realismLevelNames.getOrNull(uiState.realismLevel) ?: realismLevelNames[2]

    // 获取当前地图引擎名称
    val autoText = stringResource(R.string.map_engine_auto)
    val amapText = stringResource(R.string.map_engine_amap)
    val baiduText = stringResource(R.string.map_engine_baidu)
    val googleText = stringResource(R.string.map_engine_google)
    val currentEngineName = remember(uiState.mapEngine, autoText, amapText, baiduText, googleText) {
        when (uiState.mapEngine) {
            MapEngine.AUTO -> autoText
            MapEngine.AMAP -> amapText
            MapEngine.BAIDU -> baiduText
            MapEngine.GOOGLE -> googleText
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background(isDark)),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = tabBarHeight + 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 顶部软件品牌与简介 Hero 区域（替换原先单调的信息图标与标题）
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 18.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // 软件图标（原生平滑圆角与柔和阴影，无外层黑边缝隙）
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(18.dp),
                                clip = false,
                            )
                            .clip(RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                android.widget.ImageView(ctx).apply {
                                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                                    try {
                                        val icon =
                                            ctx.packageManager.getApplicationIcon(ctx.packageName)
                                        setImageDrawable(icon)
                                    } catch (e: Exception) {
                                        // fallback
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // 软件名称
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(Modifier.height(6.dp))

                    // 软件简介介绍
                    Text(
                        text = stringResource(R.string.app_slogan),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            // 1. 软件更新卡片
            item {
                UpdateCheckCard(
                    isDark = isDark,
                    hasNewVersion = hasNewVersion,
                    newVersionName = if (hasNewVersion) latestRelease?.versionName else null,
                    onCheckClick = onNavigateToUpdate,
                )
            }

            // 2. 设置聚合卡片：原来的 6 个"软件配置"区块拆开后，各自独立成页，
            // 这里收进一个紧凑列表，避免变成 6 个各自占一屏高度的大卡片。
            item {
                MiuixCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    Column {
                        SettingsDropdownRow(
                            icon = Icons.Rounded.Language,
                            tint = AccentBlue,
                            title = stringResource(R.string.select_language),
                            options = languageLabels,
                            selectedIndex = languageSelectedIndex,
                            onSelectedIndexChange = { index ->
                                val newCode = langList[index].code
                                if (newCode != savedLangCode) {
                                    viewModel.setLanguage(newCode)
                                    AppCompatDelegate.setApplicationLocales(
                                        if (newCode == SYSTEM_LANGUAGE_CODE) {
                                            LocaleListCompat.getEmptyLocaleList()
                                        } else {
                                            LocaleListCompat.forLanguageTags(newCode)
                                        },
                                    )
                                }
                            },
                        )
                        SettingsEntryDivider()
                        SettingsDropdownRow(
                            icon = Icons.Rounded.DarkMode,
                            tint = AccentBlue,
                            title = stringResource(R.string.dark_mode_title),
                            options = darkModeLabels,
                            selectedIndex = darkModeSelectedIndex,
                            onSelectedIndexChange = { index ->
                                val newMode = darkModeOptions[index].first
                                if (newMode != uiState.darkMode) {
                                    viewModel.setDarkMode(newMode)
                                }
                            },
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.Rounded.ZoomIn,
                            tint = AccentBlue,
                            title = stringResource(R.string.screen_scale_title),
                            previewChip = stringResource(R.string.screen_scale_percent, uiState.screenDensity),
                            onClick = onNavigateToScreenScale,
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.Rounded.Map,
                            tint = AccentGreen,
                            title = stringResource(R.string.map_config),
                            previewChip = currentEngineName,
                            onClick = onNavigateToMapEngine,
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            tint = AccentOrange,
                            title = stringResource(R.string.motion_realism_title),
                            previewChip = currentRealismLevelName,
                            onClick = onNavigateToMotionRealism,
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.Rounded.Shield,
                            tint = AccentBlue,
                            title = stringResource(R.string.root_solution_title),
                            onClick = onNavigateToRootDiagnostics,
                        )
                        SettingsEntryDivider()
                        // 本机适配状态 + 厂商适配方案（仅全局方案可选），完整进度在它的二级页面
                        SettingsEntryRow(
                            icon = Icons.Rounded.Devices,
                            tint = AccentGreen,
                            title = stringResource(R.string.system_adaptation_title),
                            previewChip = adaptationStatusChip,
                            onClick = onNavigateToVendorScheme,
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.Rounded.BatteryChargingFull,
                            tint = AccentOrange,
                            title = stringResource(R.string.background_keep_alive_title),
                            onClick = onNavigateToBackgroundKeepAlive,
                        )
                        SettingsEntryDivider()
                        SettingsEntryRow(
                            icon = Icons.Rounded.VpnKey,
                            tint = AccentBlue,
                            title = stringResource(R.string.env_datasource_tokens_title),
                            onClick = onNavigateToEnvTokens,
                        )
                    }
                }
            }

            // 3. 底部开源协议与项目链接
            item {
                Spacer(Modifier.height(6.dp))
                FooterLinks(isDark = isDark)
            }
        }
    }
}

/**
 * Miuix 风格的设置项下拉菜单，行布局复用 [SettingsEntryRow]，点击后在窗口层级弹出下拉列表。（弹窗模式）
 * 形参:
 * icon - 设置项行首显示的 ImageVector 图标。
 * tint - 应用于行首图标与预览 chip 的强调色。
 * title - 设置项标题。
 * options - 下拉菜单中展示的选项文案列表，顺序即索引顺序。
 * selectedIndex - 当前选中项的索引。
 * onSelectedIndexChange - 选中新选项时触发的回调。
 * endIcon - 行尾显示的 ImageVector 图标，默认为上下箭头图标。
 */
@Composable
private fun SettingsDropdownRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    endIcon: ImageVector = Icons.Rounded.UnfoldMore,
) {
    val safeSelectedIndex = selectedIndex.coerceIn(0, options.lastIndex.coerceAtLeast(0))
    var expanded by remember { mutableStateOf(false) }
    val entry = remember(options, safeSelectedIndex, onSelectedIndexChange) {
        DropdownEntry(
            items = options.mapIndexed { index, label ->
                DropdownItem(
                    text = label,
                    selected = index == safeSelectedIndex,
                    onClick = { onSelectedIndexChange(index) },
                )
            },
        )
    }

    SettingsEntryRow(
        icon = icon,
        tint = tint,
        title = title,
        previewChip = options.getOrNull(safeSelectedIndex),
        onClick = { expanded = true },
        endIcon = endIcon,
        popupContent = {
            WindowDropdownPopup(
                entries = listOf(entry),
                show = expanded,
                onDismiss = { expanded = false },
                onDismissFinished = {},
                maxHeight = null,
                dropdownColors = DropdownDefaults.dropdownColors(),
                collapseOnSelection = true,
            )
        },
    )
}

/**
 * 设置聚合卡片中的单行入口，由行首图标、标题、可选预览 chip 与行尾图标组成。（行模式）
 * 形参:
 * icon - 设置项行首显示的 ImageVector 图标。
 * tint - 应用于行首图标与预览 chip 的强调色。
 * title - 设置项标题。
 * onClick - 点击该行时触发的回调。
 * previewChip - 行尾图标前可选展示的预览 chip 文案。
 * endIcon - 行尾显示的 ImageVector 图标，默认为右向箭头图标。
 * popupContent - 可选弹层内容，挂载在 Row 末尾，使以该行为锚点的 Miuix 弹窗在行内布局。
 */
@Composable
private fun SettingsEntryRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    onClick: () -> Unit,
    previewChip: String? = null,
    endIcon: ImageVector = Icons.Rounded.ChevronRight,
    popupContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (previewChip != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(tint.copy(alpha = 0.1f))
                    .padding(horizontal = 7.dp, vertical = 2.5.dp),
            ) {
                Text(text = previewChip, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = tint)
            }
            Spacer(Modifier.width(8.dp))
        }
        Icon(
            imageVector = endIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp),
        )
        // 弹层内容直接挂在 Row 内，使 miuix 弹窗以整行作为锚点，不额外包裹 Box
        popupContent?.invoke()
    }
}

@Composable
private fun SettingsEntryDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.6.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
    )
}
