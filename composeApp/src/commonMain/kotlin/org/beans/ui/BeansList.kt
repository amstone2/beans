package org.beans.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.beans.BeansAppDatabase
import org.beans.db.PurchasesDataSource

@Composable
fun BeansList(database: BeansAppDatabase, innerPadding: PaddingValues) {
    val dataSource = remember(database) { PurchasesDataSource(database) }
    val purchases by remember(dataSource) { dataSource.getAllPurchases() }
        .collectAsState(initial = emptyList())

    if (purchases.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text("No beans yet — tap + to add one")
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            items(items = purchases, key = { it.purchaseId }) { purchase ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "${purchase.brand} – ${purchase.product}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        purchase.roastLevel?.let {
                            Text("Roast: $it", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            "Purchased: ${purchase.purchasedDate}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}