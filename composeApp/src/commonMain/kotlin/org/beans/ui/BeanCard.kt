package org.beans.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.beans.SelectBeanSummaries
import org.beans.BeansAppDatabase

/** One coffee. Tapping it shows or hides its details. */
@Composable
internal fun BeanCard(
    database: BeansAppDatabase,
    bean: SelectBeanSummaries,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = if (expanded) "Hide details" else "Show details", onClick = onToggle)
                // The menu button has its own space around it.
                .padding(start = 16.dp, top = 16.dp, end = 4.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bean.brand.capitalizeWords(), style = MaterialTheme.typography.labelLarge)
                Text(
                    bean.product.capitalizeWords(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            bean.averageRating?.let { RatingBadge(it) }
            Text(if (expanded) "▴" else "▾", style = MaterialTheme.typography.bodyMedium)
            PurchaseMenu(database, bean)
        }
        if (expanded) BeanDetails(database, bean)
    }
}
