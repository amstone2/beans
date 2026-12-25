package org.beans.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.beans.format.formatDate

// The date picker works in UTC milliseconds, and the database stores YYYY-MM-DD.
internal fun dateToMillis(isoDate: String): Long =
    LocalDate.parse(isoDate).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

internal fun millisToDate(millis: Long): String =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date.toString()

/**
 * Shows a date and opens a calendar when tapped. Dates after [latest] can't be picked.
 * Passing [onClear] makes the date optional.
 */
@Composable
internal fun DateField(
    label: String,
    date: String?,
    latest: String,
    onDateChange: (String) -> Unit,
    onClear: (() -> Unit)? = null,
    error: String? = null,
) {
    var pickerOpen by rememberSaveable { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = date?.let(::formatDate).orEmpty(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            isError = (error != null),
            supportingText = error?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        // Covers the text field, which would otherwise take the tap for itself.
        Box(
            Modifier
                .matchParentSize()
                .clickable(onClickLabel = "Choose a date") { pickerOpen = true }
                .semantics { contentDescription = listOfNotNull(label, date?.let(::formatDate), error).joinToString() }
        )
    }

    if (pickerOpen) {
        Calendar(
            date = date,
            latest = latest,
            onDismiss = { pickerOpen = false },
            onPick = {
                onDateChange(it)
                pickerOpen = false
            },
            onClear = if (date == null || onClear == null) null else {
                {
                    onClear()
                    pickerOpen = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Calendar(
    date: String?,
    latest: String,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
    onClear: (() -> Unit)?
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = date?.let(::dateToMillis),
        initialDisplayedMonthMillis = dateToMillis(date ?: latest),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = millisToDate(utcTimeMillis) <= latest
            override fun isSelectableYear(year: Int) = year <= latest.take(4).toInt()
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onPick(millisToDate(it)) } },
                enabled = (state.selectedDateMillis != null)
            ) {
                Text("ok")
            }
        },
        dismissButton = {
            Row {
                onClear?.let { TextButton(onClick = it) { Text("clear") } }
                TextButton(onClick = onDismiss) { Text("cancel") }
            }
        }
    ) {
        DatePicker(state)
    }
}
