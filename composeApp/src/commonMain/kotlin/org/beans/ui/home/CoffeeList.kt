package org.beans.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.beans.BeansAppDatabase
import org.beans.db.BagsDataSource
import org.beans.ui.home.filter.CoffeeSort
import org.beans.ui.home.filter.RoasterFilter
import org.beans.ui.home.filter.SortChips
import org.beans.ui.home.filter.fromRoaster
import org.beans.ui.home.filter.hasName
import org.beans.ui.home.filter.roasters
import org.beans.ui.home.filter.sortedBy

@Composable
fun CoffeeList(database: BeansAppDatabase, innerPadding: PaddingValues) {
    val dataSource = remember(database) { BagsDataSource(database) }
    // Null until the first load, so the empty message doesn't flash when the app opens.
    val loadedCoffees by remember(dataSource) { dataSource.getCoffeeSummaries() }
        .collectAsState(initial = null)
    val coffees = loadedCoffees ?: return
    var sort by rememberSaveable { mutableStateOf(CoffeeSort.NEWEST) }
    var roaster by rememberSaveable { mutableStateOf<String?>(null) }
    val roasters = remember(coffees) { coffees.roasters() }

    // Deleting a roaster's last coffee would otherwise leave an empty list.
    LaunchedEffect(roasters) {
        if (roaster != null && !roasters.hasName(roaster)) roaster = null
    }

    val visibleCoffees = remember(coffees, roaster, sort) { coffees.fromRoaster(roaster).sortedBy(sort) }
    val listState = rememberLazyListState()
    var expandedCoffeeId by rememberSaveable { mutableStateOf<Long?>(null) }

    // Only one card is open at a time. Holding the tapped card in place stops it jumping when a
    // taller card above it closes.
    fun toggle(index: Int, coffeeId: Long) {
        listState.layoutInfo.visibleItemsInfo.find { it.index == index }?.let {
            listState.requestScrollToItem(index, -it.offset)
        }
        expandedCoffeeId = if (expandedCoffeeId == coffeeId) null else coffeeId
    }

    // The list holds its place when items are added, which would leave a new bag hidden above it.
    val bagCount = coffees.sumOf { it.timesBought }
    var seenBags by remember { mutableStateOf(bagCount) }
    LaunchedEffect(bagCount) {
        if (bagCount > seenBags && sort == CoffeeSort.NEWEST) listState.animateScrollToItem(0)
        seenBags = bagCount
    }

    if (coffees.isEmpty()) {
        NoCoffeesMessage(modifier = Modifier.padding(innerPadding))
    } else {
        Column(modifier = Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding())) {
            RoasterFilter(
                roasters = roasters,
                selected = roaster,
                onSelect = {
                    roaster = it
                    listState.requestScrollToItem(0)
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            SortChips(
                sort = sort,
                onSortChange = {
                    sort = it
                    listState.requestScrollToItem(0)
                }
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 8.dp,
                    end = 16.dp,
                    // Leaves room to scroll the last card out from under the add button.
                    bottom = innerPadding.calculateBottomPadding() + 88.dp
                )
            ) {
                itemsIndexed(items = visibleCoffees, key = { _, coffee -> coffee.coffeeId }) { index, coffee ->
                    CoffeeCard(
                        database = database,
                        coffee = coffee,
                        expanded = (coffee.coffeeId == expandedCoffeeId),
                        onToggle = { toggle(index, coffee.coffeeId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NoCoffeesMessage(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("no coffees yet — tap + to add one")
    }
}
