package org.beans.ui

import com.beans.SelectCoffeeSummaries

/** A coffee for tests, which only need to spell out the values they check. */
internal fun coffee(
    id: Long,
    roaster: String = "roaster",
    name: String = "coffee $id",
    times: Long = 1,
    date: String = "2025-01-01",
    rating: Double? = null
) = SelectCoffeeSummaries(
    coffeeId = id,
    roaster = roaster,
    name = name,
    roastLevel = null,
    timesBought = times,
    lastBoughtDate = date,
    averageRating = rating
)
