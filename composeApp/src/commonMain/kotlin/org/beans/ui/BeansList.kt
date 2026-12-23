package org.beans.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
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
import org.beans.db.PurchasesDataSource

@Composable
fun BeansList(database: BeansAppDatabase, innerPadding: PaddingValues) {
    val dataSource = remember(database) { PurchasesDataSource(database) }
    // Null until the first load, so the empty message doesn't flash when the app opens.
    val loadedBeans by remember(dataSource) { dataSource.getBeanSummaries() }
        .collectAsState(initial = null)
    val beans = loadedBeans ?: return
    var sort by rememberSaveable { mutableStateOf(BeanSort.NEWEST) }
    var roaster by rememberSaveable { mutableStateOf<String?>(null) }
    val roasters = remember(beans) { beans.roasters() }
    val visibleBeans = remember(beans, roaster, sort) { beans.fromRoaster(roaster).sortedBy(sort) }
    val listState = rememberLazyListState()
    var expandedBeanId by rememberSaveable { mutableStateOf<Long?>(null) }

    // Only one card is open at a time. Holding the tapped card in place stops it jumping when a
    // taller card above it closes.
    fun toggle(index: Int, beanId: Long) {
        listState.layoutInfo.visibleItemsInfo.find { it.index == index }?.let {
            listState.requestScrollToItem(index, -it.offset)
        }
        expandedBeanId = if (expandedBeanId == beanId) null else beanId
    }

    // The list holds its place when items are added, which would leave a new purchase hidden above it.
    val purchaseCount = beans.sumOf { it.timesPurchased }
    var seenPurchases by remember { mutableStateOf(purchaseCount) }
    LaunchedEffect(purchaseCount) {
        if (purchaseCount > seenPurchases && sort == BeanSort.NEWEST) listState.animateScrollToItem(0)
        seenPurchases = purchaseCount
    }

    if (beans.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("no beans yet — tap + to add one")
        }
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
                itemsIndexed(items = visibleBeans, key = { _, bean -> bean.beanId }) { index, bean ->
                    BeanCard(
                        database = database,
                        bean = bean,
                        expanded = bean.beanId == expandedBeanId,
                        onToggle = { toggle(index, bean.beanId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SortChips(sort: BeanSort, onSortChange: (BeanSort) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TwoWaySortChip("Date", BeanSort.NEWEST, BeanSort.OLDEST, sort, onSortChange)
        TwoWaySortChip("Rating", BeanSort.HIGHEST_RATED, BeanSort.LOWEST_RATED, sort, onSortChange)
        FilterChip(
            selected = sort == BeanSort.MOST_PURCHASED,
            onClick = { onSortChange(BeanSort.MOST_PURCHASED) },
            label = { Text("Most purchased") }
        )
    }
}

/** Sorts [descending] on the first tap, then switches direction on each tap after that. */
@Composable
private fun TwoWaySortChip(
    label: String,
    descending: BeanSort,
    ascending: BeanSort,
    current: BeanSort,
    onSortChange: (BeanSort) -> Unit
) {
    val arrow = when (current) {
        descending -> " ↓"
        ascending -> " ↑"
        else -> ""
    }
    FilterChip(
        selected = current == descending || current == ascending,
        onClick = { onSortChange(if (current == descending) ascending else descending) },
        label = { Text(label + arrow) }
    )
}
