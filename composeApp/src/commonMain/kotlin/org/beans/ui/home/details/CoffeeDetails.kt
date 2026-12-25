package org.beans.ui.home.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.beans.SelectCoffeeSummaries
import org.beans.BeansAppDatabase
import org.beans.db.BagsDataSource
import org.beans.db.FlavorNotesDataSource
import org.beans.db.RecipesDataSource

private enum class CoffeeTab(val title: String) { INFO("Info"), RECIPES("Recipes") }

/** The part of a coffee's card that shows when it is open. */
@Composable
internal fun CoffeeDetails(database: BeansAppDatabase, coffee: SelectCoffeeSummaries) {
    val bagsDataSource = remember(database) { BagsDataSource(database) }
    val recipesDataSource = remember(database) { RecipesDataSource(database) }
    val flavorNotesDataSource = remember(database) { FlavorNotesDataSource(database) }

    // Null until loaded, so "no recipes yet" doesn't flash while a card opens.
    val loadedBags by remember(bagsDataSource, coffee.coffeeId) {
        bagsDataSource.selectByCoffeeId(coffee.coffeeId)
    }.collectAsState(initial = null)

    val loadedRecipes by remember(recipesDataSource, coffee.coffeeId) {
        recipesDataSource.selectByCoffeeId(coffee.coffeeId)
    }.collectAsState(initial = null)

    val loadedNotes by remember(flavorNotesDataSource, coffee.coffeeId) {
        flavorNotesDataSource.selectByCoffeeId(coffee.coffeeId)
    }.collectAsState(initial = null)

    val bags = loadedBags ?: return
    val recipes = loadedRecipes ?: return
    val notes = loadedNotes ?: return
    // Empty for a moment after the last bag is deleted, until the card itself goes.
    val latestBag = bags.firstOrNull() ?: return

    var selectedTab by rememberSaveable { mutableStateOf(CoffeeTab.INFO) }

    Column {
        SecondaryTabRow(selectedTabIndex = selectedTab.ordinal, containerColor = Color.Transparent) {
            CoffeeTab.entries.forEach { tab ->
                Tab(
                    selected = (tab == selectedTab),
                    onClick = { selectedTab = tab },
                    text = { Text(tab.title) }
                )
            }
        }
        when (selectedTab) {
            CoffeeTab.INFO -> InfoTab(bagsDataSource, coffee, notes, bags, recipes)
            CoffeeTab.RECIPES -> RecipesTab(recipesDataSource, latestBag.bagId, recipes)
        }
    }
}
