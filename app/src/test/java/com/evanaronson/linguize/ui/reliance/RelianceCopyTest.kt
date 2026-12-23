package com.evanaronson.linguize.ui.reliance

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.chat.TranslationDwell
import com.evanaronson.linguize.core.chat.TranslationReliance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lab, Translation reliance: the page's words match the rules they describe. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class RelianceCopyTest {
    private val resources = ApplicationProvider.getApplicationContext<Context>().resources

    @Test fun howItsCountedMatchesTheRules() {
        assertEquals(2_500L, TranslationDwell.NEEDED_MS)
        assertTrue(resources.getString(R.string.progress_how_translations_needed).contains("2.5 seconds"))
        val enough = resources.getString(R.string.progress_how_translations_enough)
        assertTrue(enough.contains("${TranslationReliance.MIN_WEEK_REPLIES} replies for a bar"))
        assertTrue(enough.contains("${TranslationReliance.MIN_TREND_REPLIES} replies in the last 4 weeks"))
    }
}
