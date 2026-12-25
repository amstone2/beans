package org.beans.format

/** Reads a typed number such as "10.5" or "10,5". Returns null for anything else. */
internal fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..9999.0 }

/** Reads a whole number from 0 to 9999. Returns null for anything else. */
internal fun parseWholeNumber(text: String): Long? =
    text.trim().toLongOrNull()?.takeIf { it in 0..9999 }

/** Reads a whole number from 0 to 10. Returns null for anything else. */
internal fun parseRating(text: String): Long? = parseWholeNumber(text)?.takeIf { it <= 10 }

/** Splits "Cherry, milk chocolate" into separate lowercase notes, skipping blanks and repeats. */
internal fun parseNotes(text: String): List<String> =
    text.split(',', '\n').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
