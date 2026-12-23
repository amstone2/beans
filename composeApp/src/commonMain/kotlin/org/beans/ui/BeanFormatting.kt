package org.beans.ui

import kotlin.math.roundToInt

private val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** Turns "2025-12-09" into "Dec 9, 2025". Anything else is returned unchanged. */
internal fun formatDate(isoDate: String): String {
    val parts = isoDate.split("-").map { it.toIntOrNull() }
    if (parts.size != 3) return isoDate
    val (year, month, day) = parts
    val monthName = month?.let { months.getOrNull(it - 1) }
    return if (year == null || monthName == null || day == null) isoDate else "$monthName $day, $year"
}

/** Rounds to one decimal and drops a trailing ".0", so 8.75 is "8.8" and 9.0 is "9". */
internal fun formatRating(rating: Double): String {
    val tenths = (rating * 10).roundToInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}

/** Drops a trailing ".0", so 18.0 is "18" and 10.5 stays "10.5". */
internal fun formatNumber(number: Double): String = number.toString().removeSuffix(".0")

private val decimalNumber = Regex("""\d{1,4}([.,]\d{1,2})?""")

/** Reads a typed number such as "10.5" or "10,5". Returns null for anything else. */
internal fun parseDecimal(text: String): Double? =
    text.trim().takeIf(decimalNumber::matches)?.replace(',', '.')?.toDouble()

/** Reads up to four digits. Returns null for anything else. */
internal fun parseWholeNumber(text: String): Long? =
    text.trim().takeIf { it.length in 1..4 && it.all { char -> char in '0'..'9' } }?.toLong()

/** Reads a whole number from 0 to 10. Returns null for anything else. */
internal fun parseRating(text: String): Long? = parseWholeNumber(text)?.takeIf { it <= 10 }

internal enum class RatingLevel { LOW, MEDIUM, HIGH }

/** 0–3 is low, 4–7 is medium and 8–10 is high. Averages are rounded first, so 7.5 is high. */
internal fun ratingLevel(rating: Double): RatingLevel = when (rating.roundToInt()) {
    in 0..3 -> RatingLevel.LOW
    in 4..7 -> RatingLevel.MEDIUM
    else -> RatingLevel.HIGH
}

/** Writes a count with its noun, such as "1 recipe" or "3 recipes". */
internal fun countOf(count: Long, noun: String): String = if (count == 1L) "1 $noun" else "$count ${noun}s"

/** Capitalizes the first letter of each word and leaves the rest as typed. */
internal fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercaseChar() } }

/** Splits "Cherry, milk chocolate" into separate lowercase notes, skipping blanks and repeats. */
internal fun parseNotes(text: String): List<String> =
    text.split(',', '\n').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
