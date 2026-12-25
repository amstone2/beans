package org.beans.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class DateFieldTest {

    @Test
    fun convertsDatesForTheCalendar() {
        assertEquals(0L, dateToMillis("1970-01-01"))
        listOf("2024-02-29", "2025-12-31", "2026-01-01").forEach { assertEquals(it, millisToDate(dateToMillis(it))) }
    }
}
