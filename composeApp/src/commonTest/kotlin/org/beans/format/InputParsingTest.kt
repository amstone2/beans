package org.beans.format

import kotlin.test.Test
import kotlin.test.assertEquals

class InputParsingTest {

    @Test
    fun readsRecipeNumbers() {
        assertEquals(10.5, parseDecimal(" 10.5 "))
        assertEquals(10.5, parseDecimal("10,5"))
        assertEquals(18.0, parseDecimal("18"))
        listOf("", "abc", "-1", "1.2.3", "NaN", "Infinity", "10000").forEach {
            assertEquals(null, parseDecimal(it), it)
        }
        assertEquals(30L, parseWholeNumber("30"))
        listOf("", "30.5", "-1", "30s", "10000").forEach { assertEquals(null, parseWholeNumber(it), it) }
    }

    @Test
    fun readsRatingsFromZeroToTen() {
        assertEquals(0L, parseRating("0"))
        assertEquals(10L, parseRating(" 10 "))
        listOf("", "11", "-1", "7.5").forEach { assertEquals(null, parseRating(it), it) }
    }

    @Test
    fun splitsNotes() {
        assertEquals(listOf("milk chocolate", "cherry", "plum"), parseNotes(" milk chocolate, Cherry,, cherry\nplum "))
        assertEquals(emptyList(), parseNotes(" , "))
    }
}
