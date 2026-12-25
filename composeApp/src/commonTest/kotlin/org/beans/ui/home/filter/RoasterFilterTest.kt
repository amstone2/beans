package org.beans.ui.home.filter

import kotlin.test.Test
import kotlin.test.assertEquals
import org.beans.ui.coffee

class RoasterFilterTest {

    @Test
    fun filtersByRoasterIgnoringCase() {
        val mixed = listOf(
            coffee(1, roaster = "onyx"),
            coffee(2, roaster = "Heart"),
            coffee(3, roaster = "Onyx"),
        )
        assertEquals(listOf(Roaster("Heart", 1), Roaster("onyx", 2)), mixed.roasters())
        assertEquals(listOf(1L, 3L), mixed.fromRoaster("onyx").map { it.coffeeId })
        assertEquals(mixed, mixed.fromRoaster(null))
    }

    @Test
    fun searchesRoastersByPartOfTheName() {
        val roasters = listOf(Roaster("necessary coffee", 7), Roaster("Onyx", 3))
        assertEquals(listOf("necessary coffee"), roasters.matching(" COFF ").map { it.name })
        assertEquals(roasters, roasters.matching(" "))
        assertEquals(emptyList(), roasters.matching("zzz"))
    }

    @Test
    fun knowsWhichRoastersExist() {
        val roasters = listOf(Roaster("Onyx", 3))
        assertEquals(true, roasters.hasName("onyx"))
        assertEquals(false, roasters.hasName("Heart"))
        assertEquals(false, roasters.hasName(null))
    }
}
