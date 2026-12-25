package org.beans.ui.home.details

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
import beans.composeapp.generated.resources.icon_delete
import com.beans.Bags
import com.beans.Recipes
import com.beans.SelectCoffeeSummaries
import org.beans.db.BagsDataSource
import org.beans.format.formatDate
import org.beans.ui.components.NO_VALUE
import org.beans.ui.components.RatingBadge
import org.beans.ui.components.RowButton
import org.beans.ui.components.TableCells
import org.beans.ui.components.TableHeader
import org.beans.ui.dialogs.DeleteDialog
import org.beans.ui.dialogs.RatingDialog

/** A coffee's roast level and notes, then every bag of it from oldest to newest. */
@Composable
internal fun InfoTab(
    dataSource: BagsDataSource,
    coffee: SelectCoffeeSummaries,
    notes: List<String>,
    bags: List<Bags>,
    recipes: List<Recipes>
) {
    var ratingBagId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingBagId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        InfoRow("Roast level", coffee.roastLevel.orEmpty())
        InfoRow("Notes", notes.joinToString(", "))
        TableHeader(listOf("Bought", "Roasted", "Rating"), buttonCount = 1)
        bags.asReversed().forEach { bag ->
            HorizontalDivider()
            BagRow(
                bag = bag,
                onRate = { ratingBagId = bag.bagId },
                onDelete = { deletingBagId = bag.bagId }
            )
        }
    }

    bags.find { it.bagId == ratingBagId }?.let { bag ->
        RatingDialog(
            current = bag.rating,
            onDismiss = { ratingBagId = null },
            onRate = { rating ->
                dataSource.updateRating(bag.bagId, rating)
                ratingBagId = null
            }
        )
    }

    bags.find { it.bagId == deletingBagId }?.let { bag ->
        DeleteBagDialog(
            bag = bag,
            recipeCount = recipes.count { it.bagId == bag.bagId },
            onDismiss = { deletingBagId = null },
            onDelete = {
                dataSource.deleteBag(bag.bagId, coffee.coffeeId)
                deletingBagId = null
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
private fun BagRow(bag: Bags, onRate: () -> Unit, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // Two of the three columns, so each stays as wide as its title in the header.
        TableCells(
            listOf(formatDate(bag.boughtDate), bag.roastedDate?.let(::formatDate) ?: NO_VALUE),
            modifier = Modifier.weight(2f)
        )
        RatingCell(bag.rating, onRate, modifier = Modifier.weight(1f))
        RowButton(Res.drawable.icon_delete, "Delete bag", MaterialTheme.colorScheme.error, onDelete)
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
private fun DeleteBagDialog(
    bag: Bags,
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
        title = "Delete this bag?",
        text = "bought ${formatDate(bag.boughtDate)}. ${recipeText}this can't be undone.",
        onDismiss = onDismiss,
        onDelete = onDelete
    )
}
