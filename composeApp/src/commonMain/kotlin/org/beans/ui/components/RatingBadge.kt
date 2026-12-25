package org.beans.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.beans.format.RatingLevel
import org.beans.format.formatRating
import org.beans.format.ratingLevel

/** A rating on a background that shows at a glance how good it is. */
@Composable
internal fun RatingBadge(rating: Double) {
    // The same in light and dark mode, so each color keeps its meaning.
    val (background, content) = when (ratingLevel(rating)) {
        RatingLevel.LOW -> Color(0xFFC62828) to Color.White
        RatingLevel.MEDIUM -> Color(0xFFFBC02D) to Color(0xFF2C1810)
        RatingLevel.HIGH -> Color(0xFF2E7D32) to Color.White
    }
    Surface(color = background, contentColor = content, shape = MaterialTheme.shapes.small) {
        Text(
            formatRating(rating),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
