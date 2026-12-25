package org.beans.ui.home.filter

import kotlin.test.Test
import kotlin.test.assertEquals
import org.beans.ui.coffee

class CoffeeSortTest {

    private val coffees = listOf(
        coffee(1, times = 1, date = "2025-01-01", rating = 0.0),
        coffee(2, times = 5, date = "2025-12-12", rating = 8.8),
        coffee(3, times = 1, date = "2026-05-16", rating = null),
        coffee(4, times = 5, date = "2026-01-14", rating = 8.8),
    )

    private fun order(sort: CoffeeSort) = coffees.sortedBy(sort).map { it.coffeeId }

    @Test
    fun sortsByDate() {
        assertEquals(listOf(3L, 4L, 2L, 1L), order(CoffeeSort.NEWEST))
        assertEquals(listOf(1L, 2L, 4L, 3L), order(CoffeeSort.OLDEST))
    }

    @Test
    fun sortsByRatingWithUnratedLast() {
        assertEquals(listOf(4L, 2L, 1L, 3L), order(CoffeeSort.HIGHEST_RATED))
        assertEquals(listOf(1L, 4L, 2L, 3L), order(CoffeeSort.LOWEST_RATED))
    }

    @Test
    fun sortsByMostBought() {
        assertEquals(listOf(4L, 2L, 3L, 1L), order(CoffeeSort.MOST_BOUGHT))
    }
}
