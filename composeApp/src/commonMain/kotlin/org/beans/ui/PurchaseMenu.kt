package org.beans.ui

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
import beans.composeapp.generated.resources.ic_add
import beans.composeapp.generated.resources.ic_delete
import beans.composeapp.generated.resources.ic_more
import com.beans.SelectBeanSummaries
import org.beans.BeansAppDatabase
import org.beans.db.PurchasesDataSource
import org.beans.db.RecipesDataSource
import org.jetbrains.compose.resources.painterResource

/** Adds another purchase of a coffee, or deletes all of them. */
@Composable
internal fun PurchaseMenu(database: BeansAppDatabase, bean: SelectBeanSummaries) {
    var menuOpen by remember { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    Box {
        IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(40.dp)) {
            Icon(
                painterResource(Res.drawable.ic_more),
                contentDescription = "Options for ${bean.product.capitalizeWords()}"
            )
        }
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ) {
            DropdownMenuItem(
                text = { Text("add purchase") },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                onClick = {
                    menuOpen = false
                    adding = true
                }
            )
            DropdownMenuItem(
                text = { Text("delete all purchases") },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_delete), contentDescription = null) },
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
        PurchaseDialog(database, bean, onDismiss = { adding = false })
    }
    if (deleting) {
        DeleteAllPurchasesDialog(database, bean, onDismiss = { deleting = false })
    }
}

@Composable
private fun DeleteAllPurchasesDialog(
    database: BeansAppDatabase,
    bean: SelectBeanSummaries,
    onDismiss: () -> Unit
) {
    val recipes by remember(database, bean.beanId) { RecipesDataSource(database).selectByBeanId(bean.beanId) }
        .collectAsState(initial = null)
    val recipeCount = recipes?.size ?: return

    val purchaseText = countOf(bean.timesPurchased, "purchase")
    val recipeText = if (recipeCount == 0) "" else " and ${countOf(recipeCount.toLong(), "recipe")}"
    DeleteDialog(
        title = "Delete all ${bean.product.capitalizeWords()} purchases?",
        text = "this deletes $purchaseText$recipeText, and removes the coffee from your list. this can't be undone.",
        onDismiss = onDismiss,
        onDelete = {
            onDismiss()
            PurchasesDataSource(database).deleteAllPurchases(bean.beanId)
        }
    )
}
