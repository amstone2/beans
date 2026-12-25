package org.beans.ui.dialogs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.beans.Recipes
import org.beans.db.RecipeInput
import org.beans.format.formatNumber
import org.beans.format.parseDecimal
import org.beans.format.parseWholeNumber
import org.beans.ui.components.NumberField

/** A recipe form, filled in from [initial] when there is one. Only the grind size is required. */
@Composable
internal fun RecipeDialog(
    title: String,
    initial: Recipes?,
    onDismiss: () -> Unit,
    onSave: (RecipeInput) -> Unit
) {
    var temperatureC by rememberSaveable { mutableStateOf(initial?.temperatureC.toFieldText()) }
    var grindSize by rememberSaveable { mutableStateOf(initial?.grindSize.toFieldText()) }
    var gramsIn by rememberSaveable { mutableStateOf(initial?.gramsIn.toFieldText()) }
    var gramsOut by rememberSaveable { mutableStateOf(initial?.gramsOut.toFieldText()) }
    var seconds by rememberSaveable { mutableStateOf(initial?.seconds?.toString().orEmpty()) }

    val grindSizeValue = parseDecimal(grindSize)
    val optionalFieldsValid = listOf(temperatureC, gramsIn, gramsOut).all { it.isBlank() || isDecimal(it) } &&
        (seconds.isBlank() || isWholeNumber(seconds))

    FormDialog(title, onDismiss) {
        NumberField("Temperature (°C)", temperatureC, isDecimal(temperatureC)) { temperatureC = it }
        NumberField("Grind size", grindSize, grindSizeValue != null) { grindSize = it }
        NumberField("Beans in (g)", gramsIn, isDecimal(gramsIn)) { gramsIn = it }
        NumberField("Coffee out (g)", gramsOut, isDecimal(gramsOut)) { gramsOut = it }
        NumberField(
            label = "Time (seconds)",
            value = seconds,
            isValid = isWholeNumber(seconds),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onValueChange = { seconds = it }
        )
        Button(
            onClick = {
                if (grindSizeValue != null) {
                    onSave(
                        RecipeInput(
                            grindSize = grindSizeValue,
                            temperatureC = parseDecimal(temperatureC),
                            gramsIn = parseDecimal(gramsIn),
                            gramsOut = parseDecimal(gramsOut),
                            seconds = parseWholeNumber(seconds)
                        )
                    )
                }
            },
            enabled = (grindSizeValue != null && optionalFieldsValid),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("save recipe")
        }
    }
}

private fun Double?.toFieldText(): String = this?.let(::formatNumber).orEmpty()

private fun isDecimal(text: String) = parseDecimal(text) != null

private fun isWholeNumber(text: String) = parseWholeNumber(text) != null
