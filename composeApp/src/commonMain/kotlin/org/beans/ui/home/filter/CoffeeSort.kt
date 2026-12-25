package org.beans.ui.home.filter

import com.beans.SelectCoffeeSummaries

internal enum class CoffeeSort { NEWEST, OLDEST, HIGHEST_RATED, LOWEST_RATED, MOST_BOUGHT }

/** Ties go to the coffee bought most recently. Coffees without a rating come last in both rating sorts. */
internal fun List<SelectCoffeeSummaries>.sortedBy(sort: CoffeeSort): List<SelectCoffeeSummaries> {
    val newest = compareByDescending<SelectCoffeeSummaries> { it.lastBoughtDate }
        .thenByDescending { it.coffeeId }
    val highestRated = compareByDescending<SelectCoffeeSummaries> { it.averageRating }
    val lowestRated = compareBy<SelectCoffeeSummaries, Double?>(nullsLast()) { it.averageRating }
    val mostBought = compareByDescending<SelectCoffeeSummaries> { it.timesBought }

    return sortedWith(
        when (sort) {
            CoffeeSort.NEWEST -> newest
            CoffeeSort.OLDEST -> newest.reversed()
            CoffeeSort.HIGHEST_RATED -> highestRated.then(newest)
            CoffeeSort.LOWEST_RATED -> lowestRated.then(newest)
            CoffeeSort.MOST_BOUGHT -> mostBought.then(newest)
        }
    )
}
