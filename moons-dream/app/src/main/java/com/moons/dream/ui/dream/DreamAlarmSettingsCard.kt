package com.moons.dream.ui.dream

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.moons.dream.AlarmScheduler
import com.moons.dream.AlarmSettings
import com.moons.dream.AlarmStore
import com.moons.dream.R
import com.moons.dream.ui.theme.GlassCard
import com.moons.dream.ui.theme.Mist
import com.moons.dream.ui.theme.MoonGlow
import com.moons.dream.ui.theme.moonlightTextFieldColors
import java.util.Locale

@Composable
fun DreamAlarmSettingsCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val alarmStore = remember { AlarmStore(context) }
    var settings by remember { mutableStateOf(alarmStore.load()) }
    var expanded by remember { mutableStateOf(false) }
    val timeLabel = remember(settings.hour, settings.minute) {
        String.format(Locale.KOREAN, "%d:%02d", settings.hour, settings.minute)
    }
    val headerTitle = if (settings.enabled) {
        "${stringResource(R.string.dream_alarm_settings_title)} · $timeLabel"
    } else {
        stringResource(R.string.dream_alarm_settings_title)
    }
    val notificationsAllowed =
        (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            ) && NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun persistSettings(newSettings: AlarmSettings) {
        settings = newSettings
        alarmStore.save(newSettings)
        if (newSettings.enabled) {
            AlarmScheduler.scheduleNext(context)
        } else {
            AlarmScheduler.cancel(context)
        }
    }

    LaunchedEffect(notificationsAllowed) {
        if (settings.enabled && !notificationsAllowed) {
            persistSettings(settings.copy(enabled = false))
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            persistSettings(settings.copy(enabled = true))
        } else {
            settings = settings.copy(enabled = false)
            alarmStore.save(settings.copy(enabled = false))
        }
    }

    fun enableAlarm() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED -> {
                    persistSettings(settings.copy(enabled = true))
                }
                else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            persistSettings(settings.copy(enabled = true))
        }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MoonGlow,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = stringResource(
                                if (expanded) R.string.dream_alarm_collapse else R.string.dream_alarm_expand,
                            ),
                            tint = Mist,
                        )
                    }
                }
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            enableAlarm()
                        } else {
                            persistSettings(settings.copy(enabled = false))
                        }
                    },
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.dream_alarm_settings_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Mist,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                    )
                    if (settings.enabled) {
                        OutlinedTextField(
                            value = timeLabel,
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            persistSettings(settings.copy(hour = hour, minute = minute))
                                        },
                                        settings.hour,
                                        settings.minute,
                                        true,
                                    ).show()
                                },
                            readOnly = true,
                            enabled = false,
                            label = { Text(stringResource(R.string.dream_alarm_time_label)) },
                            shape = RoundedCornerShape(16.dp),
                            colors = moonlightTextFieldColors(),
                        )
                        Text(
                            text = stringResource(R.string.dream_alarm_settings_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Mist,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
