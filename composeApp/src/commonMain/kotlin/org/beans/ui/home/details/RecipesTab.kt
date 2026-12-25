package org.beans.ui.home.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import beans.composeapp.generated.resources.Res
import beans.composeapp.generated.resources.icon_copy
import beans.composeapp.generated.resources.icon_delete
import com.beans.Recipes
import org.beans.db.RecipesDataSource
import org.beans.format.formatNumber
import org.beans.ui.components.NO_VALUE
import org.beans.ui.components.RowButton
import org.beans.ui.components.TableCells
import org.beans.ui.components.TableHeader
import org.beans.ui.dialogs.DeleteDialog
import org.beans.ui.dialogs.RecipeDialog

/** Every recipe for a coffee. New and copied ones are saved to its newest bag, the one in use now. */
@Composable
internal fun RecipesTab(dataSource: RecipesDataSource, latestBagId: Long, recipes: List<Recipes>) {
    var addingRecipe by rememberSaveable { mutableStateOf(false) }
    var copyingRecipeId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingRecipeId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingRecipeId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (recipes.isEmpty()) "no recipes yet" else "",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { addingRecipe = true }) { Text("add recipe") }
        }
        if (recipes.isNotEmpty()) {
            RecipeTable(
                recipes = recipes,
                onCopy = { copyingRecipeId = it.recipeId },
                onEdit = { editingRecipeId = it.recipeId },
                onDelete = { deletingRecipeId = it.recipeId }
            )
        }
    }

    if (addingRecipe) {
        RecipeDialog(
            title = "Add recipe",
            initial = null,
            onDismiss = { addingRecipe = false },
            onSave = { recipe ->
                dataSource.addRecipe(latestBagId, recipe)
                addingRecipe = false
            }
        )
    }

    recipes.find { it.recipeId == copyingRecipeId }?.let { original ->
        RecipeDialog(
            title = "Copy recipe",
            initial = original,
            onDismiss = { copyingRecipeId = null },
            onSave = { recipe ->
                dataSource.addRecipe(latestBagId, recipe)
                copyingRecipeId = null
            }
        )
    }

    recipes.find { it.recipeId == editingRecipeId }?.let { original ->
        RecipeDialog(
            title = "Edit recipe",
            initial = original,
            onDismiss = { editingRecipeId = null },
            onSave = { recipe ->
                dataSource.updateRecipe(original.recipeId, recipe)
                editingRecipeId = null
            }
        )
    }

    deletingRecipeId?.let { recipeId ->
        DeleteDialog(
            title = "Delete this recipe?",
            text = "this can't be undone.",
            onDismiss = { deletingRecipeId = null },
            onDelete = {
                dataSource.deleteRecipe(recipeId)
                deletingRecipeId = null
            }
        )
    }
}

/** Tapping a row edits it. The temperature column only appears when a recipe has one. */
@Composable
private fun RecipeTable(
    recipes: List<Recipes>,
    onCopy: (Recipes) -> Unit,
    onEdit: (Recipes) -> Unit,
    onDelete: (Recipes) -> Unit
) {
    val showTemperature = recipes.any { it.temperatureC != null }
    val titles = listOf("Grind", "In", "Out", "Time")

    Column {
        TableHeader(if (showTemperature) listOf("Temp") + titles else titles, buttonCount = 2)
        recipes.forEach { recipe ->
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "Edit recipe") { onEdit(recipe) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableCells(recipe.cells(showTemperature), modifier = Modifier.weight(1f))
                RowButton(Res.drawable.icon_copy, "Copy recipe", MaterialTheme.colorScheme.primary) {
                    onCopy(recipe)
                }
                RowButton(Res.drawable.icon_delete, "Delete recipe", MaterialTheme.colorScheme.error) {
                    onDelete(recipe)
                }
            }
        }
    }
}

private fun Recipes.cells(showTemperature: Boolean): List<String> {
    val cells = listOf(
        formatNumber(grindSize),
        gramsIn?.let { "${formatNumber(it)} g" } ?: NO_VALUE,
        gramsOut?.let { "${formatNumber(it)} g" } ?: NO_VALUE,
        seconds?.let { "$it s" } ?: NO_VALUE
    )
    val temperature = temperatureC?.let { "${formatNumber(it)}°" } ?: NO_VALUE
    return if (showTemperature) listOf(temperature) + cells else cells
}
