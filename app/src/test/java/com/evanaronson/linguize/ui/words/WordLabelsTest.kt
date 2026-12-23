package com.evanaronson.linguize.ui.words

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A row says right and wrong apart, with the share right, so neither reads as the other. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class WordLabelsTest {
    private val resources = ApplicationProvider.getApplicationContext<Application>().resources

    @Test
    fun theLabelsSayRightAndWrong() {
        assertEquals("Used wrong", resources.getString(R.string.lab_words_filter_tried))
        assertEquals("Used wrong", resources.getString(R.string.lab_words_detail_tried))
        assertEquals("Used right", resources.getString(R.string.lab_words_detail_right))
        assertEquals("80%", resources.getString(R.string.lab_words_percent, 80))
        assertEquals("Most misused", resources.getString(R.string.lab_words_sort_most_misused))
    }
}
