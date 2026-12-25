package org.beans

import kotlin.test.Test
import kotlin.test.assertTrue

class TodayTest {

    @Test
    fun usesTheDatabaseDateFormat() {
        assertTrue(Regex("""20\d\d-[01]\d-[0-3]\d""").matches(today()), today())
    }
}
