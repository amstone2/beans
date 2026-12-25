package org.beans.ui.addbag

import kotlin.test.Test
import kotlin.test.assertEquals
import org.beans.ui.coffee

class SuggestionsTest {

    @Test
    fun suggestsRoastersAndCoffees() {
        val coffees = listOf(
            coffee(1, roaster = "ojai coffee", name = "ethiopia", date = "2025-01-01"),
            coffee(2, roaster = "ojai coffee", name = "ojai moment", date = "2025-12-12"),
            coffee(3, roaster = "oslo", name = "thor", date = "2026-05-16"),
            coffee(4, roaster = "coffee lab", name = "ethiopia", date = "2026-01-14"),
        )
        assertEquals(listOf("oslo", "coffee lab", "ojai coffee"), coffees.suggestRoasters(""))
        assertEquals(listOf("oslo", "ojai coffee"), coffees.suggestRoasters("O").take(2))
        assertEquals(listOf("coffee lab", "ojai coffee"), coffees.suggestRoasters("coffee"))
        assertEquals(emptyList(), coffees.suggestRoasters("Oslo "))
        assertEquals(listOf("ojai moment"), coffees.suggestCoffees("mo", "Ojai Coffee").map { it.name })
        assertEquals(listOf(4L, 1L), coffees.suggestCoffees("eth", "").map { it.coffeeId })
        assertEquals(emptyList(), coffees.suggestCoffees("", "somewhere new"))
    }

    @Test
    fun findsASavedCoffeeByItsExactName() {
        val coffees = listOf(coffee(1, roaster = "oslo", name = "thor"), coffee(2, roaster = "onyx", name = "thor"))
        assertEquals(2L, coffees.findCoffee(" Onyx ", "THOR")?.coffeeId)
        assertEquals(null, coffees.findCoffee("onyx", "tho"))
        assertEquals(null, coffees.findCoffee("", ""))
    }
}
