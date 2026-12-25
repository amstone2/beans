package org.beans.ui.addbag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import beans.composeapp.generated.resources.Res
import beans.composeapp.generated.resources.icon_add
import com.beans.SelectCoffeeSummaries
import org.beans.BeansAppDatabase
import org.beans.db.BagsDataSource
import org.beans.db.FlavorNotesDataSource
import org.beans.format.parseNotes
import org.beans.format.parseRating
import org.beans.today
import org.beans.ui.components.DateField
import org.beans.ui.components.NumberField
import org.beans.ui.components.SuggestionField
import org.beans.ui.dialogs.FormDialog
import org.jetbrains.compose.resources.painterResource

private val roastLevels = listOf("light", "medium", "dark")

@Composable
fun AddBagButton(database: BeansAppDatabase) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    FloatingActionButton(onClick = { dialogOpen = true }) {
        Icon(painterResource(Res.drawable.icon_add), contentDescription = "Add bag")
    }

    if (dialogOpen) {
        BagDialog(database, coffee = null, onDismiss = { dialogOpen = false })
    }
}

/** Adds a bag. [coffee] fills in the coffee when it is already known. */
@Composable
internal fun BagDialog(database: BeansAppDatabase, coffee: SelectCoffeeSummaries?, onDismiss: () -> Unit) {
    FormDialog(title = "Add bag", onDismiss = onDismiss) {
        BagForm(database, coffee, onSaved = onDismiss)
    }
}

@Composable
private fun ColumnScope.BagForm(database: BeansAppDatabase, coffee: SelectCoffeeSummaries?, onSaved: () -> Unit) {
    val dataSource = remember(database) { BagsDataSource(database) }
    val coffees by remember(dataSource) { dataSource.getCoffeeSummaries() }
        .collectAsState(initial = listOfNotNull(coffee))
    val focusManager = LocalFocusManager.current
    val today = remember { today() }

    var roaster by rememberSaveable { mutableStateOf(coffee?.roaster.orEmpty()) }
    var name by rememberSaveable { mutableStateOf(coffee?.name.orEmpty()) }
    var roastLevel by rememberSaveable { mutableStateOf(coffee?.roastLevel) }
    var notes by rememberSaveable { mutableStateOf("") }
    var boughtDate by rememberSaveable { mutableStateOf(today) }
    var roastedDate by rememberSaveable { mutableStateOf<String?>(null) }
    var rating by rememberSaveable { mutableStateOf("") }

    val askForNotes = hasNoNotes(database, coffees.findCoffee(roaster, name)?.coffeeId)
    val ratingValue = parseRating(rating)
    val ratingValid = rating.isBlank() || ratingValue != null
    val roastedAfterBuying = roastedDate.let { it != null && it > boughtDate }

    SuggestionField(
        label = "Roaster",
        value = roaster,
        onValueChange = { roaster = it },
        suggestions = remember(coffees, roaster) { coffees.suggestRoasters(roaster) },
        suggestionText = { it },
        onPick = {
            roaster = it
            focusManager.moveFocus(FocusDirection.Next)
        }
    )
    SuggestionField(
        label = "Name",
        value = name,
        onValueChange = { name = it },
        suggestions = remember(coffees, name, roaster) { coffees.suggestCoffees(name, roaster) },
        suggestionText = {
            if (roaster.isBlank()) "${it.name} · ${it.roaster}"
            else it.name
        },
        onPick = {
            roaster = it.roaster
            name = it.name
            roastLevel = it.roastLevel
            focusManager.clearFocus()
        }
    )
    RoastLevelChips(roastLevel, onChange = { roastLevel = it })
    if (askForNotes) NotesField(notes, onValueChange = { notes = it })
    DateField("Bought", boughtDate, latest = today, onDateChange = { boughtDate = it })
    DateField(
        label = "Roasted (optional)",
        date = roastedDate,
        latest = boughtDate,
        onDateChange = { roastedDate = it },
        onClear = { roastedDate = null },
        error = if (roastedAfterBuying) "this is after the day you bought it" else null
    )
    NumberField(
        label = "Rating, 0–10 (optional)",
        value = rating,
        isValid = ratingValid,
        keyboardType = KeyboardType.Number,
        imeAction = ImeAction.Done,
        onValueChange = { rating = it }
    )
    Button(
        onClick = {
            dataSource.addBag(
                roaster = roaster,
                name = name,
                roastLevel = roastLevel,
                boughtDate = boughtDate,
                roastedDate = roastedDate,
                rating = ratingValue,
                notes = if (askForNotes) parseNotes(notes) else emptyList()
            )
            onSaved()
        },
        enabled = roaster.isNotBlank() && name.isNotBlank() && ratingValid && !roastedAfterBuying,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("save bag")
    }
}

/** True for a new coffee, which has no [coffeeId] yet, and for a saved one without notes. */
@Composable
private fun hasNoNotes(database: BeansAppDatabase, coffeeId: Long?): Boolean {
    if (coffeeId == null) return true
    val notes by remember(database, coffeeId) { FlavorNotesDataSource(database).selectByCoffeeId(coffeeId) }
        .collectAsState(initial = null)
    return notes?.isEmpty() ?: false
}

@Composable
private fun NotesField(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Notes (optional)") },
        placeholder = { Text("cherry, milk chocolate") },
        maxLines = 3,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )
}

/** More than one can be picked, for coffees between two levels such as "medium, dark". */
@Composable
private fun RoastLevelChips(roastLevel: String?, onChange: (String?) -> Unit) {
    val selected = roastLevel.orEmpty().split(",").map { it.trim().lowercase() }

    fun toggle(level: String) {
        val levels = if (level in selected) selected - level else selected + level
        // Filtering the full list keeps the levels in order, from light to dark.
        onChange(roastLevels.filter { it in levels }.joinToString(", ").ifEmpty { null })
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        roastLevels.forEach { level ->
            FilterChip(
                selected = (level in selected),
                onClick = { toggle(level) },
                label = { Text(level) }
            )
        }
    }
}
