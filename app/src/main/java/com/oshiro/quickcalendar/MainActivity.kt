package com.oshiro.quickcalendar

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.oshiro.quickcalendar.domain.model.AppLanguage
import com.oshiro.quickcalendar.domain.voice.VoiceTaskParser
import com.oshiro.quickcalendar.ui.calendar.CalendarScreen
import com.oshiro.quickcalendar.ui.calendar.CalendarViewModel
import com.oshiro.quickcalendar.ui.editor.TaskEditorSheet
import com.oshiro.quickcalendar.ui.settings.SettingsScreen
import com.oshiro.quickcalendar.ui.theme.QuickCalendarTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: CalendarViewModel by viewModels()
    private val pendingVoiceLaunch = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        handleLaunchIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            val shouldStartVoice by pendingVoiceLaunch.collectAsStateWithLifecycle()

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { /* handled via live status check in Settings */ }

            val voiceLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spoken = matches?.firstOrNull()?.trim()
                if (!spoken.isNullOrEmpty()) {
                    onVoiceTextRecognized(spoken)
                }
            }

            fun startVoiceCapture() {
                val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_hint))
                }
                runCatching {
                    voiceLauncher.launch(speechIntent)
                }.onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.voice_unavailable),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            LaunchedEffect(shouldStartVoice) {
                if (shouldStartVoice) {
                    pendingVoiceLaunch.value = false
                    startVoiceCapture()
                }
            }

            LaunchedEffect(uiState.settings.themeStyle) {
                val style = if (uiState.settings.themeStyle.isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            QuickCalendarTheme(themeStyle = uiState.settings.themeStyle) {
                NavHost(navController = navController, startDestination = ROUTE_CALENDAR) {
                    composable(ROUTE_CALENDAR) {
                        CalendarScreen(
                            uiState = uiState,
                            onSetViewMode = viewModel::setViewMode,
                            onSelectDate = viewModel::selectDate,
                            onGoToToday = viewModel::goToToday,
                            onNavigatePrevious = viewModel::navigatePrevious,
                            onNavigateNext = viewModel::navigateNext,
                            onToggleTask = viewModel::toggleTaskCompleted,
                            onToggleSubtask = viewModel::toggleSubtask,
                            onMoveOverdueToToday = viewModel::moveOverdueToToday,
                            onEditTask = viewModel::openEditTaskEditor,
                            onAddTaskClick = { viewModel.openNewTaskEditor() },
                            onVoiceInputClick = { startVoiceCapture() },
                            onSelectThemeStyle = viewModel::setThemeStyle,
                            onOpenSettings = { navController.navigate(ROUTE_SETTINGS) }
                        )

                        uiState.editorDraft?.let { draft ->
                            TaskEditorSheet(
                                draft = draft,
                                onUpdateDraft = viewModel::updateDraft,
                                onDismiss = viewModel::closeEditor,
                                onSave = viewModel::saveCurrentDraft,
                                onDelete = viewModel::deleteTask,
                                onVoiceInputClick = { startVoiceCapture() }
                            )
                        }
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            settings = uiState.settings,
                            onBack = { navController.popBackStack() },
                            onSetDailySummaryEnabled = viewModel::setDailySummaryEnabled,
                            onSetDailySummaryTime = viewModel::setDailySummaryTime,
                            onSetDefaultReminderMinutes = viewModel::setDefaultReminderMinutes,
                            onSetFirstDayOfWeek = viewModel::setFirstDayOfWeek,
                            onSetAppLanguage = { lang ->
                                viewModel.setAppLanguage(lang)
                                applyLocale(lang)
                            },
                            onSetThemeStyle = viewModel::setThemeStyle,
                            onSetWidgetStyle = viewModel::setWidgetStyle,
                            onSendTestNotification = viewModel::sendTestNotification,
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun onVoiceTextRecognized(spokenText: String) {
        val parsed = VoiceTaskParser.parse(spokenText)
        viewModel.applyParsedVoiceInput(parsed)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        val openEpochDay = intent.getLongExtra(EXTRA_OPEN_EPOCH_DAY, Long.MIN_VALUE)
        if (openEpochDay != Long.MIN_VALUE) {
            viewModel.selectDate(LocalDate.ofEpochDay(openEpochDay))
        }
        when (intent.action) {
            ACTION_ADD_TASK -> viewModel.openNewTaskEditor()
            ACTION_VOICE_TASK -> pendingVoiceLaunch.value = true
        }
    }

    private fun applyLocale(language: AppLanguage) {
        val locales = if (language == AppLanguage.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    companion object {
        const val ROUTE_CALENDAR = "calendar"
        const val ROUTE_SETTINGS = "settings"

        const val ACTION_ADD_TASK = "com.oshiro.quickcalendar.ACTION_ADD_TASK"
        const val ACTION_VOICE_TASK = "com.oshiro.quickcalendar.ACTION_VOICE_TASK"
        const val EXTRA_OPEN_EPOCH_DAY = "extra_open_epoch_day"
    }
}
