package com.evanaronson.linguize.ui.progress

import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.time.dayLevel
import com.evanaronson.linguize.ui.time.monthWeeks
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** What Progress shows for the language chosen and the languages in the writer's data. */
class ProgressLayoutTest {
    @Test fun allLanguagesHasEveryLanguageInUseTheWritersFirst() {
        assertEquals(ProgressContent.All(listOf("ca", "es", "en", "fr")), progressContent(null, listOf("fr", "es", null, "en", "ca", "es")))
        assertEquals(ProgressContent.All(listOf("es", "ca")), progressContent(null, listOf("ca", "es"), mine = listOf("es", "ca")))
    }

    @Test fun aChosenLanguageShowsOnlyThatLanguage() {
        assertEquals(ProgressContent.One("ca"), progressContent("ca", listOf("es", "ca")))
    }

    @Test fun withOneLanguageInUseAllOfThemIsThatOne() {
        assertEquals(ProgressContent.One("es"), progressContent(null, listOf("es", null)))
    }

    @Test fun nothingWrittenShowsNothing() {
        assertEquals(ProgressContent.Nothing, progressContent(null, emptyList()))
        assertEquals(ProgressContent.Nothing, progressContent(null, listOf(null)))
        assertEquals("Written, but not in the one chosen", ProgressContent.Nothing, progressContent("fr", listOf("es", "ca")))
        assertEquals("None in any, whatever is chosen", ProgressContent.Nothing, progressContent("ca", emptyList()))
    }

    @Test fun conjugationsOnlyWhereThereIsMorphology() {
        assertEquals(listOf(ProgressView.Words, ProgressView.Patterns, ProgressView.Conjugations, ProgressView.Phrasebook), progressPlaces("es"))
        assertEquals(listOf(ProgressView.Words, ProgressView.Patterns, ProgressView.Phrasebook), progressPlaces("en"))
    }

    @Test fun endsOfLinesNeverCoverEachOther() {
        assertEquals("Level with the line's end when there's room", listOf((-2).dp, 40.dp), endsOf(listOf(100, 50), 96.dp))
        val close = endsOf(listOf(99, 100, 98), 96.dp)
        val sorted = close.sorted()
        assertTrue("$close", sorted.zipWithNext().all { (a, b) -> b - a >= 30.dp })
        assertEquals("The highest first", listOf(1, 0, 2), close.indices.sortedBy { close[it] })
    }

    @Test fun aDaysColourIsItsPartOfTheMost() {
        assertEquals(listOf(0, 1, 1, 2, 4, 4), listOf(0L, 1L, 25L, 26L, 76L, 100L).map { dayLevel(it, 100) })
    }

    @Test fun aMonthIsNamedWhereItStartsIfThereIsRoom() {
        // 26 weeks from Monday 25 May 2026: its Sunday is the last of May, so May has one column and no name.
        val weeks = monthWeeks(LocalDate.of(2026, 5, 25))
        assertEquals(1, weeks.first())
        assertTrue(weeks.zipWithNext().all { (a, b) -> b - a >= 3 })
    }
}
