package com.evanaronson.linguize.ui.conjugations

import com.evanaronson.linguize.core.conjugations.Cell
import com.evanaronson.linguize.core.conjugations.ConjugationMap
import com.evanaronson.linguize.core.morphology.Tense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ConjugationPageTest {
    @Test
    fun theOtherFormsRowIsTheNonFiniteFormsWithoutAPerson() {
        val cells = otherFormCells()
        assertEquals(listOf(Tense.Infinitive, Tense.Gerund, Tense.Participle), cells.map { it.tense })
        assertEquals(ConjugationMap.NON_FINITE, cells.map { it.tense })
        cells.forEach { assertEquals(null, it.person) }
        // Each opens the same cell page as the grid, by its token.
        assertEquals(cells, cells.map { Cell.read(it.token) })
    }

    @Test
    fun otherFormsHaveShortHeadersAndFullNames() {
        val short = ConjugationMap.NON_FINITE.map { it.abbreviationResource() }
        val full = ConjugationMap.NON_FINITE.map { it.labelResource("es") }
        assertEquals(3, short.distinct().size)
        short.zip(full).forEach { (abbreviation, name) -> assertNotEquals(name, abbreviation) }
    }

    @Test
    fun aVerbOpensItsLexemeInWords() {
        assertEquals("hablar/v", verbWordKey("hablar"))
        assertEquals("x", VERB_WORD_LEVEL.token)
    }
}
