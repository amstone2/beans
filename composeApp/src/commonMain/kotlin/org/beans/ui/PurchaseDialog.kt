package org.beans.ui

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
import beans.composeapp.generated.resources.ic_add
import com.beans.SelectBeanSummaries
import org.beans.BeansAppDatabase
import org.beans.db.NotesDataSource
import org.beans.db.PurchasesDataSource
import org.beans.today
import org.jetbrains.compose.resources.painterResource

private val roastLevels = listOf("light", "medium", "dark")

@Composable
fun AddPurchaseButton(database: BeansAppDatabase) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    FloatingActionButton(onClick = { dialogOpen = true }) {
        Icon(painterResource(Res.drawable.ic_add), contentDescription = "Add purchase")
    }

    if (dialogOpen) {
        PurchaseDialog(database, bean = null, onDismiss = { dialogOpen = false })
    }
}

/** Adds a purchase. [bean] fills in the coffee when it is already known. */
@Composable
internal fun PurchaseDialog(database: BeansAppDatabase, bean: SelectBeanSummaries?, onDismiss: () -> Unit) {
    FormDialog(title = "Add purchase", onDismiss = onDismiss) {
        PurchaseForm(database, bean, onSaved = onDismiss)
    }
}

@Composable
private fun ColumnScope.PurchaseForm(database: BeansAppDatabase, bean: SelectBeanSummaries?, onSaved: () -> Unit) {
    val dataSource = remember(database) { PurchasesDataSource(database) }
    val beans by remember(dataSource) { dataSource.getBeanSummaries() }
        .collectAsState(initial = listOfNotNull(bean))
    val focusManager = LocalFocusManager.current
    val today = remember { today() }

    var roaster by rememberSaveable { mutableStateOf(bean?.brand.orEmpty().capitalizeWords()) }
    var product by rememberSaveable { mutableStateOf(bean?.product.orEmpty().capitalizeWords()) }
    var roastLevel by rememberSaveable { mutableStateOf(bean?.roastLevel) }
    var notes by rememberSaveable { mutableStateOf("") }
    var purchasedDate by rememberSaveable { mutableStateOf(today) }
    var roastedDate by rememberSaveable { mutableStateOf<String?>(null) }
    var rating by rememberSaveable { mutableStateOf("") }

    val askForNotes = hasNoNotes(database, beans.findCoffee(roaster, product)?.beanId)
    val ratingValue = parseRating(rating)
    val ratingValid = rating.isBlank() || ratingValue != null
    val roastedAfterPurchase = roastedDate.let { it != null && it > purchasedDate }

    SuggestionField(
        label = "Roaster",
        value = roaster,
        onValueChange = { roaster = it },
        suggestions = remember(beans, roaster) { beans.suggestRoasters(roaster) },
        suggestionText = { it.capitalizeWords() },
        onPick = {
            roaster = it.capitalizeWords()
            focusManager.moveFocus(FocusDirection.Next)
        }
    )
    SuggestionField(
        label = "Product",
        value = product,
        onValueChange = { product = it },
        suggestions = remember(beans, product, roaster) { beans.suggestCoffees(product, roaster) },
        suggestionText = {
            if (roaster.isBlank()) "${it.product.capitalizeWords()} · ${it.brand.capitalizeWords()}"
            else it.product.capitalizeWords()
        },
        onPick = {
            roaster = it.brand.capitalizeWords()
            product = it.product.capitalizeWords()
            roastLevel = it.roastLevel
            focusManager.clearFocus()
        }
    )
    RoastLevelChips(roastLevel, onChange = { roastLevel = it })
    if (askForNotes) NotesField(notes, onValueChange = { notes = it })
    DateField("Bought", purchasedDate, latest = today, onDateChange = { purchasedDate = it })
    DateField(
        label = "Roasted (optional)",
        date = roastedDate,
        latest = purchasedDate,
        onDateChange = { roastedDate = it },
        onClear = { roastedDate = null },
        error = if (roastedAfterPurchase) "this is after the day you bought it" else null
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
            dataSource.addPurchase(
                brand = roaster,
                product = product,
                roastLevel = roastLevel,
                purchasedDate = purchasedDate,
                roastedDate = roastedDate,
                rating = ratingValue,
                notes = if (askForNotes) parseNotes(notes) else emptyList()
            )
            onSaved()
        },
        enabled = roaster.isNotBlank() && product.isNotBlank() && ratingValid && !roastedAfterPurchase,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("save purchase")
    }
}

/** True for a new coffee, which has no [beanId] yet, and for a saved one without notes. */
@Composable
private fun hasNoNotes(database: BeansAppDatabase, beanId: Long?): Boolean {
    if (beanId == null) return true
    val notes by remember(database, beanId) { NotesDataSource(database).selectByBeanId(beanId) }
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
            FilterChip(selected = level in selected, onClick = { toggle(level) }, label = { Text(level) })
        }
    }
}
