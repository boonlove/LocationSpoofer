package com.vincenthzr.locationspoofer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vincenthzr.locationspoofer.data.model.MapEngine
import com.vincenthzr.locationspoofer.data.model.extensions.activeEngine
import com.vincenthzr.locationspoofer.ui.R

@Composable
fun ApiKeyWarningDialog(
    isDomesticEnvironment: Boolean,
    mapEngine: MapEngine,
    onDismiss: () -> Unit,
) {
    val activeEngine = mapEngine.activeEngine(isDomesticEnvironment = isDomesticEnvironment)

    val mapName = stringResource(
        when (activeEngine) {
            MapEngine.AMAP -> R.string.map_engine_amap
            MapEngine.BAIDU -> R.string.map_engine_baidu
            else -> R.string.map_engine_google
        },
    )
    LocalizedDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.api_key_required_title, mapName),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(
                        R.string.api_key_required_message,
                        mapName,
                        stringResource(R.string.tab_info),
                        stringResource(R.string.map_config),
                    ),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.confirm))
                    }
                }
            }
        }
    }
}
