package org.beans.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.beans.SelectBeanSummaries

internal data class Roaster(val name: String, val coffeeCount: Int)

/** Every roaster in alphabetical order. Names that differ only in letter case are the same roaster. */
internal fun List<SelectBeanSummaries>.roasters(): List<Roaster> =
    groupBy { it.brand.lowercase() }
        .map { (_, coffees) -> Roaster(coffees.first().brand, coffees.size) }
        .sortedBy { it.name.lowercase() }

/** Keeps one roaster's coffees, or all of them when [name] is null. */
internal fun List<SelectBeanSummaries>.fromRoaster(name: String?): List<SelectBeanSummaries> =
    if (name == null) this else filter { it.brand.equals(name, ignoreCase = true) }

/** Keeps roasters whose name contains [query], ignoring letter case and surrounding spaces. */
internal fun List<Roaster>.matching(query: String): List<Roaster> =
    filter { it.name.contains(query.trim(), ignoreCase = true) }

/** A chip showing the current roaster. Tapping it opens a list to pick another, or all of them. */
@Composable
internal fun RoasterFilter(
    roasters: List<Roaster>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var pickerOpen by remember { mutableStateOf(false) }

    FilterChip(
        selected = selected != null,
        onClick = { pickerOpen = true },
        label = {
            Text(
                "${selected?.capitalizeWords() ?: "All roasters"} ▾",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier
    )

    if (pickerOpen) {
        RoasterPicker(
            roasters = roasters,
            selected = selected,
            onDismiss = { pickerOpen = false },
            onSelect = {
                pickerOpen = false
                onSelect(it)
            }
        )
    }
}

@Composable
private fun RoasterPicker(
    roasters: List<Roaster>,
    selected: String?,
    onDismiss: () -> Unit,
    onSelect: (String?) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matches = remember(roasters, query) { roasters.matching(query) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.large, tonalElevation = 6.dp) {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                Text(
                    "Choose a roaster",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search roasters") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
                // A fixed height keeps the search box still while the list gets shorter.
                LazyColumn(modifier = Modifier.height(400.dp)) {
                    if (query.isBlank()) {
                        item {
                            RoasterRow(
                                name = "All roasters",
                                coffeeCount = roasters.sumOf { it.coffeeCount },
                                selected = selected == null,
                                onClick = { onSelect(null) }
                            )
                        }
                    } else if (matches.isEmpty()) {
                        item {
                            Text(
                                "no roasters found",
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                            )
                        }
                    }
                    items(matches, key = { it.name }) { roaster ->
                        RoasterRow(
                            name = roaster.name.capitalizeWords(),
                            coffeeCount = roaster.coffeeCount,
                            selected = roaster.name.equals(selected, ignoreCase = true),
                            onClick = { onSelect(roaster.name) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoasterRow(name: String, coffeeCount: Int, selected: Boolean, onClick: () -> Unit) {
    Surface(color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text("$coffeeCount", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
