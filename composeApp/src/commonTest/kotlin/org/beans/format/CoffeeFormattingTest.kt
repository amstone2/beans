package org.beans.format

import kotlin.test.Test
import kotlin.test.assertEquals

class CoffeeFormattingTest {

    @Test
    fun formatsCardText() {
        assertEquals("Dec 9, 2025", formatDate("2025-12-09"))
        assertEquals("not a date", formatDate("not a date"))
        assertEquals("2025-13-01", formatDate("2025-13-01"))
        assertEquals("8.8", formatRating(8.75))
        assertEquals("9", formatRating(9.0))
        assertEquals("0", formatRating(0.0))
        assertEquals("18", formatNumber(18.0))
        assertEquals("19.6", formatNumber(19.6))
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
}
