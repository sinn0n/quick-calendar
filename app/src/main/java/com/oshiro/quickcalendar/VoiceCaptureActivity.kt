package com.oshiro.quickcalendar

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.oshiro.quickcalendar.data.repository.SettingsRepository
import com.oshiro.quickcalendar.data.repository.TaskRepository
import com.oshiro.quickcalendar.domain.model.Task
import com.oshiro.quickcalendar.domain.ports.TaskAlarmController
import com.oshiro.quickcalendar.domain.ports.WidgetRefresher
import com.oshiro.quickcalendar.domain.voice.VoiceTaskParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * Lightweight translucent voice capture entry point.
 * Can be invoked from any screen or lock screen via Android Assist gesture (ACTION_ASSIST),
 * Quick Settings Tile, App Shortcut, or Widget mic button without opening the full calendar UI.
 */
@AndroidEntryPoint
class VoiceCaptureActivity : AppCompatActivity() {

    @Inject lateinit var taskRepository: TaskRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var alarmController: TaskAlarmController
    @Inject lateinit var widgetRefresher: WidgetRefresher

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()

        if (spoken.isNullOrEmpty()) {
            finish()
            return@registerForActivityResult
        }

        lifecycleScope.launch {
            val parsed = VoiceTaskParser.parse(spoken)
            val title = parsed.title.ifBlank { spoken }
            val date = parsed.date ?: LocalDate.now()
            val defaultReminder = settingsRepository.getSettingsOnce().defaultReminderMinutes

            val task = Task(
                title = title,
                date = date,
                startTime = parsed.time,
                reminderOffsetMinutes = defaultReminder
            )
            val id = taskRepository.upsertTask(task)
            alarmController.scheduleTaskReminder(task.copy(id = id))
            widgetRefresher.refreshAll()

            val locale = Locale.getDefault()
            val datePart = date.format(DateTimeFormatter.ofPattern("d MMM", locale))
            val timePart = parsed.time?.format(DateTimeFormatter.ofPattern("HH:mm"))
            val summary = if (timePart != null) "$title · $datePart $timePart" else "$title · $datePart"

            Toast.makeText(
                this@VoiceCaptureActivity,
                getString(R.string.voice_quick_saved, summary),
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_hint))
        }

        runCatching {
            speechLauncher.launch(speechIntent)
        }.onFailure {
            Toast.makeText(this, getString(R.string.voice_unavailable), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        const val ACTION_VOICE_CAPTURE = "com.oshiro.quickcalendar.ACTION_VOICE_CAPTURE"
    }
}
