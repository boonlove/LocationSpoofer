package com.vincenthzr.locationspoofer.ui.screen.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vincenthzr.locationspoofer.data.model.AppState
import com.vincenthzr.locationspoofer.data.model.DarkMode
import com.vincenthzr.locationspoofer.ui.R
import com.vincenthzr.locationspoofer.ui.theme.AccentBlue
import com.vincenthzr.locationspoofer.ui.theme.AccentOrange
import com.vincenthzr.locationspoofer.ui.theme.AppColors
import com.vincenthzr.locationspoofer.ui.theme.noRippleClickable
import com.vincenthzr.locationspoofer.viewmodel.MainViewModel
import com.vincenthzr.locationspoofer.viewmodel.setDarkMode
import com.vincenthzr.locationspoofer.viewmodel.setEnableBlur
import com.vincenthzr.locationspoofer.viewmodel.setEnableFloatingBottomBar
import com.vincenthzr.locationspoofer.viewmodel.setScreenDensity
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.popup.WindowDropdownPopup

private const val MIN_SCREEN_DENSITY = 80
private const val MAX_SCREEN_DENSITY = 110

@Composable
fun ThemeSettingsScreen(
    viewModel: MainViewModel,
    uiState: AppState,
    isDark: Boolean = isSystemInDarkTheme(),
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val darkModeOptions = remember {
        listOf(
            DarkMode.SYSTEM to R.string.dark_mode_system,
            DarkMode.LIGHT to R.string.dark_mode_light,
            DarkMode.DARK to R.string.dark_mode_dark,
        )
    }
    val darkModeLabels = darkModeOptions.map { (_, titleRes) -> stringResource(titleRes) }
    val darkModeSelectedIndex = darkModeOptions.indexOfFirst { it.first == uiState.darkMode }.coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background(isDark)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xFF22272E) else Color.White)
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE5E8EC),
                            shape = CircleShape,
                        )
                        .noRippleClickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = if (isDark) Color.White else Color(0xFF1A1D20),
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.theme_settings_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.theme_settings_desc),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GroupTitle(stringResource(R.string.theme_settings_group_interface))
                MiuixCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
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
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.BlurOn,
                        tint = AccentBlue,
                        title = stringResource(R.string.theme_settings_enable_blur),
                        summary = stringResource(R.string.theme_settings_enable_blur_summary),
                        checked = uiState.enableBlur,
                        onCheckedChange = { viewModel.setEnableBlur(it) },
                    )
                    SettingsDivider()
                    ScreenScaleCard(uiState) { viewModel.setScreenDensity(it) }
                }
                // ScreenScaleCard(uiState) { viewModel.setScreenDensity(it) }

                GroupTitle(stringResource(R.string.theme_settings_group_navigation))
                MiuixCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    val bottomBarStyles = listOf(
                        stringResource(R.string.theme_settings_floating_bottom_bar_default),
                        stringResource(R.string.theme_settings_floating_bottom_bar_ios),
                    )
                    SettingsDropdownRow(
                        icon = Icons.Rounded.Layers,
                        tint = AccentOrange,
                        title = stringResource(R.string.theme_settings_floating_bottom_bar),
                        options = bottomBarStyles,
                        selectedIndex = if (uiState.enableFloatingBottomBar) 1 else 0,
                        onSelectedIndexChange = { index ->
                            viewModel.setEnableFloatingBottomBar(index == 1)
                        },
                    )
                }

                HintRow(stringResource(R.string.theme_settings_hint), isDark)
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
    )
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon = icon, tint = tint)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = summary,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun SettingsDropdownRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick = { expanded = true })
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon = icon, tint = tint)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(tint.copy(alpha = 0.1f))
                .padding(horizontal = 7.dp, vertical = 2.5.dp),
        ) {
            Text(
                text = options.getOrNull(safeSelectedIndex).orEmpty(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.UnfoldMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp),
        )
        WindowDropdownPopup(
            entries = listOf(entry),
            show = expanded,
            onDismiss = { expanded = false },
            onDismissFinished = {},
            maxHeight = null,
            dropdownColors = DropdownDefaults.dropdownColors(),
            collapseOnSelection = true,
        )
    }
}

@Composable
private fun ScreenScaleCard(uiState: AppState, onChange: (Int) -> Unit) {
    // 拖动时只更新本地预览，松手后才落库并立即重绘全局密度
    var localScale by remember(uiState.screenDensity) {
        mutableFloatStateOf(uiState.screenDensity.toFloat())
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(icon = Icons.Rounded.ZoomIn, tint = AccentBlue)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.screen_scale_title),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.screen_scale_desc),
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.screen_scale_percent, localScale.roundToInt()),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AccentBlue,
                modifier = Modifier.align(Alignment.Bottom),
            )
        }

        Spacer(Modifier.height(4.dp))

        Slider(
            value = localScale,
            onValueChange = { localScale = it },
            onValueChangeFinished = { onChange(localScale.roundToInt()) },
            modifier = Modifier.fillMaxWidth(),
            valueRange = MIN_SCREEN_DENSITY.toFloat()..MAX_SCREEN_DENSITY.toFloat(),
            steps = MAX_SCREEN_DENSITY - MIN_SCREEN_DENSITY - 1,
            showKeyPoints = true,
            keyPoints = listOf(80f, 90f, 100f, 110f),
            magnetThreshold = 1f,
            hapticEffect = SliderDefaults.SliderHapticEffect.Step,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.screen_scale_percent, MIN_SCREEN_DENSITY),
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            )
            Text(
                text = stringResource(R.string.screen_scale_percent, MAX_SCREEN_DENSITY),
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(0.6.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
    )
}

@Composable
private fun IconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun HintRow(text: String, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Rounded.Info,
            null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
    }
}
