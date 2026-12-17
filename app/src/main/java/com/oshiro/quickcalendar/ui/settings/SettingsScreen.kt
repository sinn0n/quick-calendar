package com.oshiro.quickcalendar.ui.settings

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.oshiro.quickcalendar.R
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.model.AppSettings
import com.oshiro.quickcalendar.domain.model.AppThemeStyle
import com.oshiro.quickcalendar.domain.model.WidgetStyle
import com.oshiro.quickcalendar.ui.theme.LocalQuickCalendarTokens
import com.oshiro.quickcalendar.ui.theme.ThemeStyleGrid
import com.oshiro.quickcalendar.ui.theme.ThemedBackdrop
import com.oshiro.quickcalendar.ui.theme.bentoCardSurface
import java.time.DayOfWeek
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSetDailySummaryEnabled: (Boolean) -> Unit,
    onSetDailySummaryTime: (Int, Int) -> Unit,
    onSetDefaultReminderMinutes: (Int?) -> Unit,
    onSetFirstDayOfWeek: (DayOfWeek) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit,
    onSetThemeStyle: (AppThemeStyle) -> Unit,
    onSetWidgetStyle: (WidgetStyle) -> Unit,
    onSendTestNotification: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showSummaryTimePicker by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val tokens = LocalQuickCalendarTokens.current
    val notificationsGranted = remember(refreshTick) { isNotificationGranted(context) }
    val exactAlarmsGranted = remember(refreshTick) { isExactAlarmGranted(context) }
    val batteryUnrestricted = remember(refreshTick) { isIgnoringBatteryOptimizations(context) }

    ThemedBackdrop(tokens = tokens) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = tokens.textPrimary,
                        navigationIconContentColor = tokens.textPrimary
                    ),
                    title = { Text(stringResource(R.string.settings)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Appearance / 4 Theme Switcher
                Text(
                    text = stringResource(R.string.settings_theme_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                ThemeStyleGrid(
                    selectedStyle = settings.themeStyle,
                    onSelectStyle = onSetThemeStyle
                )

                Text(
                    text = stringResource(R.string.settings_widget_style_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val widgetStyles = listOf(
                        WidgetStyle.LIQUID_GLASS to R.string.widget_style_liquid_glass,
                        WidgetStyle.BENTO_SOFT to R.string.widget_style_bento_soft,
                        WidgetStyle.LIQUID_DARK to R.string.widget_style_liquid_dark,
                        WidgetStyle.EDITORIAL to R.string.widget_style_editorial,
                        WidgetStyle.AURORA_OLED to R.string.widget_style_aurora_oled
                    )
                    widgetStyles.forEach { (style, labelRes) ->
                        FilterChip(
                            selected = settings.widgetStyle == style,
                            onClick = { onSetWidgetStyle(style) },
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }

                HorizontalDivider()

                // Quick Voice Assist trigger (Siri-like)
                Text(
                    text = stringResource(R.string.settings_voice_assist_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    modifier = Modifier.bentoCardSurface(tokens, shape = RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_voice_assist_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FilledTonalButton(
                            onClick = { openVoiceAssistantSettings(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.settings_voice_assist_button))
                        }
                    }
                }

                HorizontalDivider()
            // Notifications section
            Text(
                text = stringResource(R.string.settings_notifications_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_daily_summary),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = settings.dailySummaryEnabled,
                    onCheckedChange = onSetDailySummaryEnabled
                )
            }

            if (settings.dailySummaryEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_daily_summary_time),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    FilledTonalButton(onClick = { showSummaryTimePicker = true }) {
                        Text(
                            String.format(
                                Locale.US,
                                "%02d:%02d",
                                settings.dailySummaryHour,
                                settings.dailySummaryMinute
                            )
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.settings_default_reminder),
                style = MaterialTheme.typography.bodyMedium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf<Int?>(null, 0, 5, 15, 30, 60)
                options.forEach { offset ->
                    val label = when (offset) {
                        null -> stringResource(R.string.reminder_none)
                        0 -> stringResource(R.string.reminder_at_time)
                        else -> stringResource(R.string.reminder_minutes_before, offset)
                    }
                    FilterChip(
                        selected = settings.defaultReminderMinutes == offset,
                        onClick = { onSetDefaultReminderMinutes(offset) },
                        label = { Text(label) }
                    )
                }
            }

            FilledTonalButton(
                onClick = onSendTestNotification,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(stringResource(R.string.settings_test_notification))
            }

            HorizontalDivider()

            // Calendar & Language
            Text(
                text = stringResource(R.string.settings_calendar_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.settings_first_day_of_week),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.firstDayOfWeek == DayOfWeek.MONDAY,
                    onClick = { onSetFirstDayOfWeek(DayOfWeek.MONDAY) },
                    label = { Text(stringResource(R.string.monday)) }
                )
                FilterChip(
                    selected = settings.firstDayOfWeek == DayOfWeek.SUNDAY,
                    onClick = { onSetFirstDayOfWeek(DayOfWeek.SUNDAY) },
                    label = { Text(stringResource(R.string.sunday)) }
                )
            }

            Text(
                text = stringResource(R.string.settings_language),
                style = MaterialTheme.typography.bodyMedium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val languages = listOf(
                    AppLanguage.SYSTEM to R.string.language_system,
                    AppLanguage.RU to R.string.language_ru,
                    AppLanguage.EN to R.string.language_en
                )
                languages.forEach { (lang, resId) ->
                    FilterChip(
                        selected = settings.appLanguage == lang,
                        onClick = { onSetAppLanguage(lang) },
                        label = { Text(stringResource(resId)) }
                    )
                }
            }

            HorizontalDivider()

            // MagicOS & Background Reliability
            Text(
                text = stringResource(R.string.settings_reliability_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier.bentoCardSurface(tokens, shape = RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PermissionStatusRow(
                        title = stringResource(R.string.settings_notif_perm_title),
                        granted = notificationsGranted,
                        onConfigure = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                onRequestNotificationPermission()
                            } else {
                                openAppNotificationSettings(context)
                            }
                        }
                    )
                    PermissionStatusRow(
                        title = stringResource(R.string.settings_exact_alarm_title),
                        granted = exactAlarmsGranted,
                        onConfigure = { openExactAlarmSettings(context) }
                    )
                    PermissionStatusRow(
                        title = stringResource(R.string.settings_battery_title),
                        granted = batteryUnrestricted,
                        onConfigure = { requestIgnoreBatteryOptimizations(context) }
                    )
                    HorizontalDivider()
                    Text(
                        text = stringResource(R.string.magicos_tip),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSummaryTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = settings.dailySummaryHour,
            initialMinute = settings.dailySummaryMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showSummaryTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetDailySummaryTime(timeState.hour, timeState.minute)
                        showSummaryTimePicker = false
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showSummaryTimePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    granted: Boolean,
    onConfigure: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(
                    text = stringResource(if (granted) R.string.status_granted else R.string.status_action_needed),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }
        if (!granted) {
            TextButton(onClick = onConfigure) {
                Text(stringResource(R.string.settings_open))
            }
        }
    }
}

private fun isNotificationGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun isExactAlarmGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

private fun openVoiceAssistantSettings(context: Context) {
    val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        val fallback = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }
}

private fun requestIgnoreBatteryOptimizations(context: Context) {
    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }
}
