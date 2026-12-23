package org.beans.ui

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
import com.beans.SelectBeanSummaries
import org.beans.BeansAppDatabase
import org.beans.db.NotesDataSource
import org.beans.db.PurchasesDataSource
import org.beans.db.RecipesDataSource

private enum class BeanTab(val title: String) { INFO("Info"), RECIPES("Recipes") }

/** The part of a coffee's card that shows when it is open. */
@Composable
internal fun BeanDetails(database: BeansAppDatabase, bean: SelectBeanSummaries) {
    val purchasesDataSource = remember(database) { PurchasesDataSource(database) }
    val recipesDataSource = remember(database) { RecipesDataSource(database) }
    val notesDataSource = remember(database) { NotesDataSource(database) }

    // Null until loaded, so "no recipes yet" doesn't flash while a card opens.
    val loadedPurchases by remember(purchasesDataSource, bean.beanId) {
        purchasesDataSource.selectByBeanId(bean.beanId)
    }.collectAsState(initial = null)
    val loadedRecipes by remember(recipesDataSource, bean.beanId) {
        recipesDataSource.selectByBeanId(bean.beanId)
    }.collectAsState(initial = null)
    val loadedNotes by remember(notesDataSource, bean.beanId) {
        notesDataSource.selectByBeanId(bean.beanId)
    }.collectAsState(initial = null)

    val purchases = loadedPurchases ?: return
    val recipes = loadedRecipes ?: return
    val notes = loadedNotes ?: return
    // Empty for a moment after the last purchase is deleted, until the card itself goes.
    val latestPurchase = purchases.firstOrNull() ?: return

    var selectedTab by rememberSaveable { mutableStateOf(BeanTab.INFO) }

    Column {
        SecondaryTabRow(selectedTabIndex = selectedTab.ordinal, containerColor = Color.Transparent) {
            BeanTab.entries.forEach { tab ->
                Tab(selected = tab == selectedTab, onClick = { selectedTab = tab }, text = { Text(tab.title) })
            }
        }
        when (selectedTab) {
            BeanTab.INFO -> InfoTab(purchasesDataSource, bean, notes, purchases, recipes)
            BeanTab.RECIPES -> RecipesTab(recipesDataSource, latestPurchase.purchaseId, recipes)
        }
    }
}
