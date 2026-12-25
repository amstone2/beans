package org.beans.ui.home.filter

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The buttons that choose the order of the list. */
@Composable
internal fun SortChips(sort: CoffeeSort, onSortChange: (CoffeeSort) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TwoWaySortChip("Date", CoffeeSort.NEWEST, CoffeeSort.OLDEST, sort, onSortChange)
        TwoWaySortChip("Rating", CoffeeSort.HIGHEST_RATED, CoffeeSort.LOWEST_RATED, sort, onSortChange)
        FilterChip(
            selected = (sort == CoffeeSort.MOST_BOUGHT),
            onClick = { onSortChange(CoffeeSort.MOST_BOUGHT) },
            label = { Text("Most bought") }
        )
    }
}

/** Sorts [descending] on the first tap, then switches direction on each tap after that. */
@Composable
private fun TwoWaySortChip(
    label: String,
    descending: CoffeeSort,
    ascending: CoffeeSort,
    current: CoffeeSort,
    onSortChange: (CoffeeSort) -> Unit
) {
    val arrow = when (current) {
        descending -> " ↓"
        ascending -> " ↑"
        else -> ""
    }
    FilterChip(
        selected = (current == descending || current == ascending),
        onClick = { onSortChange(if (current == descending) ascending else descending) },
        label = { Text(label + arrow) }
    )
}
