package org.beans.ui.addbag

import com.beans.SelectCoffeeSummaries
import org.beans.ui.home.filter.CoffeeSort
import org.beans.ui.home.filter.fromRoaster
import org.beans.ui.home.filter.sortedBy

private const val MAX_SUGGESTIONS = 5

/** Roasters matching what's typed, or the ones bought from most recently when nothing is. */
internal fun List<SelectCoffeeSummaries>.suggestRoasters(typed: String): List<String> =
    sortedBy(CoffeeSort.NEWEST)
        .distinctBy { it.roaster.lowercase() }
        .bestMatches(typed) { it.roaster }
        .map { it.roaster }

/** Coffees matching what's typed, only from [roaster] when one is entered. */
internal fun List<SelectCoffeeSummaries>.suggestCoffees(typed: String, roaster: String): List<SelectCoffeeSummaries> =
    fromRoaster(roaster.trim().ifEmpty { null })
        .sortedBy(CoffeeSort.NEWEST)
        .bestMatches(typed) { it.name }

/** The saved coffee with this exact roaster and name, ignoring letter case and surrounding spaces. */
internal fun List<SelectCoffeeSummaries>.findCoffee(roaster: String, name: String): SelectCoffeeSummaries? =
    fromRoaster(roaster.trim()).find { it.name.equals(name.trim(), ignoreCase = true) }

/** Names starting with [typed] come first. Nothing is suggested once the full name has been typed. */
private fun <T> List<T>.bestMatches(typed: String, name: (T) -> String): List<T> {
    val query = typed.trim()
    val matches = filter { name(it).contains(query, ignoreCase = true) }
    if (matches.size == 1 && name(matches.single()).equals(query, ignoreCase = true)) return emptyList()
    return matches.sortedByDescending { name(it).startsWith(query, ignoreCase = true) }.take(MAX_SUGGESTIONS)
}
