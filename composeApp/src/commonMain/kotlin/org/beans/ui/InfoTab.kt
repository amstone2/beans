package org.beans.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import beans.composeapp.generated.resources.Res
import beans.composeapp.generated.resources.ic_delete
import com.beans.Purchases
import com.beans.Recipes
import com.beans.SelectBeanSummaries
import org.beans.db.PurchasesDataSource

/** A coffee's roast level and notes, then every purchase of it from oldest to newest. */
@Composable
internal fun InfoTab(
    dataSource: PurchasesDataSource,
    bean: SelectBeanSummaries,
    notes: List<String>,
    purchases: List<Purchases>,
    recipes: List<Recipes>
) {
    var ratingPurchaseId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingPurchaseId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        InfoRow("Roast level", bean.roastLevel.orEmpty())
        InfoRow("Notes", notes.joinToString(", "))
        TableHeader(listOf("Purchased", "Roasted", "Rating"), buttonCount = 1)
        purchases.asReversed().forEach { purchase ->
            HorizontalDivider()
            PurchaseRow(
                purchase = purchase,
                onRate = { ratingPurchaseId = purchase.purchaseId },
                onDelete = { deletingPurchaseId = purchase.purchaseId }
            )
        }
    }

    purchases.find { it.purchaseId == ratingPurchaseId }?.let { purchase ->
        RatingDialog(
            current = purchase.rating,
            onDismiss = { ratingPurchaseId = null },
            onRate = { rating ->
                dataSource.updateRating(purchase.purchaseId, rating)
                ratingPurchaseId = null
            }
        )
    }

    purchases.find { it.purchaseId == deletingPurchaseId }?.let { purchase ->
        DeletePurchaseDialog(
            purchase = purchase,
            recipeCount = recipes.count { it.purchaseId == purchase.purchaseId },
            onDismiss = { deletingPurchaseId = null },
            onDelete = {
                dataSource.deletePurchase(purchase.purchaseId, bean.beanId)
                deletingPurchaseId = null
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value.ifEmpty { NO_VALUE }.lowercase(),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PurchaseRow(purchase: Purchases, onRate: () -> Unit, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // Two of the three columns, so each stays as wide as its title in the header.
        TableCells(
            listOf(formatDate(purchase.purchasedDate), purchase.roastedDate?.let(::formatDate) ?: NO_VALUE),
            modifier = Modifier.weight(2f)
        )
        RatingCell(purchase.rating, onRate, modifier = Modifier.weight(1f))
        RowButton(Res.drawable.ic_delete, "Delete purchase", MaterialTheme.colorScheme.error, onDelete)
    }
}

@Composable
private fun RatingCell(rating: Long?, onRate: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClickLabel = "Change rating", onClick = onRate)
    ) {
        if (rating == null) {
            Text(
                "add rating",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            RatingBadge(rating.toDouble())
        }
    }
}

@Composable
private fun DeletePurchaseDialog(
    purchase: Purchases,
    recipeCount: Int,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val recipeText = when (recipeCount) {
        0 -> ""
        1 -> "its recipe will be deleted too. "
        else -> "its $recipeCount recipes will be deleted too. "
    }
    DeleteDialog(
        title = "Delete this purchase?",
        text = "bought ${formatDate(purchase.purchasedDate)}. ${recipeText}this can't be undone.",
        onDismiss = onDismiss,
        onDelete = onDelete
    )
}
