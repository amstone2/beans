package org.beans.ui

import com.beans.SelectBeanSummaries

private const val MAX_SUGGESTIONS = 5

/** Roasters matching what's typed, or the ones bought from most recently when nothing is. */
internal fun List<SelectBeanSummaries>.suggestRoasters(typed: String): List<String> =
    sortedBy(BeanSort.NEWEST)
        .distinctBy { it.brand.lowercase() }
        .bestMatches(typed) { it.brand }
        .map { it.brand }

/** Coffees matching what's typed, only from [roaster] when one is entered. */
internal fun List<SelectBeanSummaries>.suggestCoffees(typed: String, roaster: String): List<SelectBeanSummaries> =
    fromRoaster(roaster.trim().ifEmpty { null })
        .sortedBy(BeanSort.NEWEST)
        .bestMatches(typed) { it.product }

/** The saved coffee with this exact roaster and product, ignoring letter case and surrounding spaces. */
internal fun List<SelectBeanSummaries>.findCoffee(roaster: String, product: String): SelectBeanSummaries? =
    fromRoaster(roaster.trim()).find { it.product.equals(product.trim(), ignoreCase = true) }

/** Names starting with [typed] come first. Nothing is suggested once the full name has been typed. */
private fun <T> List<T>.bestMatches(typed: String, name: (T) -> String): List<T> {
    val query = typed.trim()
    val matches = filter { name(it).contains(query, ignoreCase = true) }
    if (matches.size == 1 && name(matches.single()).equals(query, ignoreCase = true)) return emptyList()
    return matches.sortedByDescending { name(it).startsWith(query, ignoreCase = true) }.take(MAX_SUGGESTIONS)
}
