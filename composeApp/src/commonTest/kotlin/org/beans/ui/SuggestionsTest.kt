package org.beans.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class SuggestionsTest {

    @Test
    fun suggestsRoastersAndCoffees() {
        val coffees = listOf(
            bean(1, brand = "ojai coffee", product = "ethiopia", date = "2025-01-01"),
            bean(2, brand = "ojai coffee", product = "ojai moment", date = "2025-12-12"),
            bean(3, brand = "oslo", product = "thor", date = "2026-05-16"),
            bean(4, brand = "coffee lab", product = "ethiopia", date = "2026-01-14"),
        )
        assertEquals(listOf("oslo", "coffee lab", "ojai coffee"), coffees.suggestRoasters(""))
        assertEquals(listOf("oslo", "ojai coffee"), coffees.suggestRoasters("O").take(2))
        assertEquals(listOf("coffee lab", "ojai coffee"), coffees.suggestRoasters("coffee"))
        assertEquals(emptyList(), coffees.suggestRoasters("Oslo "))
        assertEquals(listOf("ojai moment"), coffees.suggestCoffees("mo", "Ojai Coffee").map { it.product })
        assertEquals(listOf(4L, 1L), coffees.suggestCoffees("eth", "").map { it.beanId })
        assertEquals(emptyList(), coffees.suggestCoffees("", "somewhere new"))
    }

    @Test
    fun findsASavedCoffeeByItsExactName() {
        val coffees = listOf(bean(1, brand = "oslo", product = "thor"), bean(2, brand = "onyx", product = "thor"))
        assertEquals(2L, coffees.findCoffee(" Onyx ", "THOR")?.beanId)
        assertEquals(null, coffees.findCoffee("onyx", "tho"))
        assertEquals(null, coffees.findCoffee("", ""))
    }
}
