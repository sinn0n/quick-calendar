package com.oshiro.quickcalendar

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LocalizationAndResourcesTest {

    @Test
    fun `english and russian string resources load cleanly for core UI and notifications`() {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()

        val enContext = baseContext.createConfigurationContext(
            Configuration(baseContext.resources.configuration).apply { setLocale(Locale.ENGLISH) }
        )
        val ruContext = baseContext.createConfigurationContext(
            Configuration(baseContext.resources.configuration).apply { setLocale(Locale("ru")) }
        )

        assertEquals("Month", enContext.getString(R.string.view_month))
        assertEquals("Месяц", ruContext.getString(R.string.view_month))

        assertEquals("Week", enContext.getString(R.string.view_week))
        assertEquals("Неделя", ruContext.getString(R.string.view_week))

        assertEquals("Done", enContext.getString(R.string.notification_action_done))
        assertEquals("Выполнено", ruContext.getString(R.string.notification_action_done))

        assertNotEquals(
            enContext.getString(R.string.widget_today_name),
            ruContext.getString(R.string.widget_today_name)
        )
    }
}
