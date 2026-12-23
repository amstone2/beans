package org.beans.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class RoasterFilterTest {

    @Test
    fun filtersByRoasterIgnoringCase() {
        val mixed = listOf(
            bean(1, brand = "onyx"),
            bean(2, brand = "Heart"),
            bean(3, brand = "Onyx"),
        )
        assertEquals(listOf(Roaster("Heart", 1), Roaster("onyx", 2)), mixed.roasters())
        assertEquals(listOf(1L, 3L), mixed.fromRoaster("onyx").map { it.beanId })
        assertEquals(mixed, mixed.fromRoaster(null))
    }

    @Test
    fun searchesRoastersByPartOfTheName() {
        val roasters = listOf(Roaster("necessary coffee", 7), Roaster("Onyx", 3))
        assertEquals(listOf("necessary coffee"), roasters.matching(" COFF ").map { it.name })
        assertEquals(roasters, roasters.matching(" "))
        assertEquals(emptyList(), roasters.matching("zzz"))
    }
}
