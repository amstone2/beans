package org.beans.format

import kotlin.math.roundToInt
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

private val displayDate = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(Padding.NONE)
    chars(", ")
    year()
}

/** Turns "2025-12-09" into "Dec 9, 2025". Anything else is returned unchanged. */
internal fun formatDate(isoDate: String): String =
    LocalDate.Formats.ISO.parseOrNull(isoDate)?.format(displayDate) ?: isoDate

/** Rounds to one decimal and drops a trailing ".0", so 8.75 is "8.8" and 9.0 is "9". */
internal fun formatRating(rating: Double): String = formatNumber((rating * 10).roundToInt() / 10.0)

/** Drops a trailing ".0", so 18.0 is "18" and 10.5 stays "10.5". */
internal fun formatNumber(number: Double): String = number.toString().removeSuffix(".0")

internal enum class RatingLevel { LOW, MEDIUM, HIGH }

/** 0–3 is low, 4–7 is medium and 8–10 is high. Averages are rounded first, so 7.5 is high. */
internal fun ratingLevel(rating: Double): RatingLevel = when (rating.roundToInt()) {
    in 0..3 -> RatingLevel.LOW
    in 4..7 -> RatingLevel.MEDIUM
    else -> RatingLevel.HIGH
}

/** Writes a count with its noun, such as "1 recipe" or "3 recipes". */
internal fun countOf(count: Long, noun: String): String = if (count == 1L) "1 $noun" else "$count ${noun}s"
