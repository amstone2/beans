package org.beans.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class BeanFormattingTest {

    @Test
    fun formatsCardText() {
        assertEquals("Dec 9, 2025", formatDate("2025-12-09"))
        assertEquals("not a date", formatDate("not a date"))
        assertEquals("2025-13-01", formatDate("2025-13-01"))
        assertEquals("8.8", formatRating(8.75))
        assertEquals("9", formatRating(9.0))
        assertEquals("0", formatRating(0.0))
        assertEquals("Joe & The Juice", "joe & the juice".capitalizeWords())
    }

    @Test
    fun readsAndShowsRecipeNumbers() {
        assertEquals(10.5, parseDecimal(" 10.5 "))
        assertEquals(10.5, parseDecimal("10,5"))
        assertEquals(18.0, parseDecimal("18"))
        listOf("", "abc", "-1", "1.2.3", "NaN", "1e3").forEach { assertEquals(null, parseDecimal(it), it) }
        assertEquals(30L, parseWholeNumber("30"))
        listOf("", "30.5", "-1", "30s").forEach { assertEquals(null, parseWholeNumber(it), it) }
        assertEquals("18", formatNumber(18.0))
        assertEquals("19.6", formatNumber(19.6))
    }

    @Test
    fun readsRatingsFromZeroToTen() {
        assertEquals(0L, parseRating("0"))
        assertEquals(10L, parseRating(" 10 "))
        listOf("", "11", "-1", "7.5").forEach { assertEquals(null, parseRating(it), it) }
    }

    @Test
    fun ratingLevelsMatchTheColorRanges() {
        listOf(0.0, 3.0, 3.4).forEach { assertEquals(RatingLevel.LOW, ratingLevel(it), "$it") }
        listOf(3.5, 4.0, 7.0, 7.4).forEach { assertEquals(RatingLevel.MEDIUM, ratingLevel(it), "$it") }
        listOf(7.5, 8.0, 10.0).forEach { assertEquals(RatingLevel.HIGH, ratingLevel(it), "$it") }
    }

    @Test
    fun writesCountsWithTheirNoun() {
        assertEquals("1 recipe", countOf(1, "recipe"))
        assertEquals("3 recipes", countOf(3, "recipe"))
    }

    @Test
    fun splitsNotes() {
        assertEquals(listOf("milk chocolate", "cherry", "plum"), parseNotes(" milk chocolate, Cherry,, cherry\nplum "))
        assertEquals(emptyList(), parseNotes(" , "))
    }
}
