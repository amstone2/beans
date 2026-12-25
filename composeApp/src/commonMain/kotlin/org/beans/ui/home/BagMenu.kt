package org.beans.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import beans.composeapp.generated.resources.Res
import beans.composeapp.generated.resources.icon_add
import beans.composeapp.generated.resources.icon_delete
import beans.composeapp.generated.resources.icon_more
import com.beans.SelectCoffeeSummaries
import org.beans.BeansAppDatabase
import org.beans.db.BagsDataSource
import org.beans.db.RecipesDataSource
import org.beans.format.countOf
import org.beans.ui.addbag.BagDialog
import org.beans.ui.dialogs.DeleteDialog
import org.jetbrains.compose.resources.painterResource

/** Adds another bag of a coffee, or deletes all of them. */
@Composable
internal fun BagMenu(database: BeansAppDatabase, coffee: SelectCoffeeSummaries) {
    var menuOpen by remember { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(40.dp)) {
            Icon(
                painterResource(Res.drawable.icon_more),
                contentDescription = "Options for ${coffee.name}"
            )
        }
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ) {
            DropdownMenuItem(
                text = { Text("add bag") },
                leadingIcon = { Icon(painterResource(Res.drawable.icon_add), contentDescription = null) },
                onClick = {
                    menuOpen = false
                    adding = true
                }
            )
            DropdownMenuItem(
                text = { Text("delete all bags") },
                leadingIcon = { Icon(painterResource(Res.drawable.icon_delete), contentDescription = null) },
                colors = MenuDefaults.itemColors(
                    textColor = MaterialTheme.colorScheme.error,
                    leadingIconColor = MaterialTheme.colorScheme.error
                ),
                onClick = {
                    menuOpen = false
                    deleting = true
                }
            )
        }
    }

    if (adding) {
        BagDialog(database, coffee, onDismiss = { adding = false })
    }
    if (deleting) {
        DeleteAllBagsDialog(database, coffee, onDismiss = { deleting = false })
    }
}

@Composable
private fun DeleteAllBagsDialog(
    database: BeansAppDatabase,
    coffee: SelectCoffeeSummaries,
    onDismiss: () -> Unit
) {
    val recipes by remember(database, coffee.coffeeId) { RecipesDataSource(database).selectByCoffeeId(coffee.coffeeId) }
        .collectAsState(initial = null)
    val recipeCount = recipes?.size ?: return

    val bagText = countOf(coffee.timesBought, "bag")
    val recipeText = if (recipeCount == 0) "" else " and ${countOf(recipeCount.toLong(), "recipe")}"
    DeleteDialog(
        title = "Delete all ${coffee.name} bags?",
        text = "this deletes $bagText$recipeText, and removes the coffee from your list. this can't be undone.",
        onDismiss = onDismiss,
        onDelete = {
            onDismiss()
            BagsDataSource(database).deleteAllBags(coffee.coffeeId)
        }
    )
}
