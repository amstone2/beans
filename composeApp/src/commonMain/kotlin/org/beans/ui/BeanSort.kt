package org.beans.ui

import com.beans.SelectBeanSummaries

internal enum class BeanSort { NEWEST, OLDEST, HIGHEST_RATED, LOWEST_RATED, MOST_PURCHASED }

/** Ties go to the coffee bought most recently. Coffees without a rating come last in both rating sorts. */
internal fun List<SelectBeanSummaries>.sortedBy(sort: BeanSort): List<SelectBeanSummaries> {
    val newest = compareByDescending<SelectBeanSummaries> { it.lastPurchasedDate }
        .thenByDescending { it.beanId }

    return sortedWith(
        when (sort) {
            BeanSort.NEWEST -> newest
            BeanSort.OLDEST -> newest.reversed()
            BeanSort.HIGHEST_RATED -> compareByDescending<SelectBeanSummaries> { it.averageRating }.then(newest)
            BeanSort.LOWEST_RATED -> compareBy<SelectBeanSummaries, Double?>(nullsLast()) { it.averageRating }
                .then(newest)
            BeanSort.MOST_PURCHASED -> compareByDescending<SelectBeanSummaries> { it.timesPurchased }.then(newest)
        }
    )
}
