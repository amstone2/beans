package org.beans.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.beans.ui.components.RatingBadge

private const val RATINGS_PER_ROW = 4

/** Picks a rating from 0 to 10 with one tap, or removes the [current] one. */
@Composable
internal fun RatingDialog(current: Long?, onDismiss: () -> Unit, onRate: (Long?) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate this bag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                (0L..10L).chunked(RATINGS_PER_ROW).forEach { ratings ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        ratings.forEach { rating ->
                            Surface(
                                color = if (rating == current) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    Color.Transparent
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.heightIn(min = 52.dp).clickable { onRate(rating) }
                                ) {
                                    RatingBadge(rating.toDouble())
                                }
                            }
                        }
                        repeat(RATINGS_PER_ROW - ratings.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("cancel") } },
        dismissButton = {
            if (current != null) TextButton(onClick = { onRate(null) }) { Text("remove rating") }
        }
    )
}
