package org.beans.ui

import com.beans.SelectBeanSummaries

/** A coffee for tests, which only need to spell out the values they check. */
internal fun bean(
    id: Long,
    brand: String = "brand",
    product: String = "product $id",
    times: Long = 1,
    date: String = "2025-01-01",
    rating: Double? = null
) = SelectBeanSummaries(
    beanId = id,
    brand = brand,
    product = product,
    roastLevel = null,
    timesPurchased = times,
    lastPurchasedDate = date,
    averageRating = rating
)
