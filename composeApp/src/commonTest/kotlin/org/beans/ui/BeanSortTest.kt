package org.beans.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class BeanSortTest {

    private val beans = listOf(
        bean(1, times = 1, date = "2025-01-01", rating = 0.0),
        bean(2, times = 5, date = "2025-12-12", rating = 8.8),
        bean(3, times = 1, date = "2026-05-16", rating = null),
        bean(4, times = 5, date = "2026-01-14", rating = 8.8),
    )

    private fun order(sort: BeanSort) = beans.sortedBy(sort).map { it.beanId }

    @Test
    fun sortsByDate() {
        assertEquals(listOf(3L, 4L, 2L, 1L), order(BeanSort.NEWEST))
        assertEquals(listOf(1L, 2L, 4L, 3L), order(BeanSort.OLDEST))
    }

    @Test
    fun sortsByRatingWithUnratedLast() {
        assertEquals(listOf(4L, 2L, 1L, 3L), order(BeanSort.HIGHEST_RATED))
        assertEquals(listOf(1L, 4L, 2L, 3L), order(BeanSort.LOWEST_RATED))
    }

    @Test
    fun sortsByMostPurchased() {
        assertEquals(listOf(4L, 2L, 3L, 1L), order(BeanSort.MOST_PURCHASED))
    }
}
