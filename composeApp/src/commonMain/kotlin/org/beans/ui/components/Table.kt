package org.beans.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Shown in place of a value that was never filled in. */
internal const val NO_VALUE = "–"

private val rowButtonSize = 40.dp

/** Column titles, with space kept on the right for each row's [buttonCount] buttons. */
@Composable
internal fun TableHeader(titles: List<String>, buttonCount: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        TableCells(titles, Modifier.weight(1f), MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(rowButtonSize * buttonCount))
    }
}

/** Equally wide cells, so rows line up with each other and with the header. */
@Composable
internal fun TableCells(
    cells: List<String>,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium
) {
    Row(modifier = modifier) {
        cells.forEach { cell ->
            Text(cell, style = style, maxLines = 1, softWrap = false, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun RowButton(icon: DrawableResource, description: String, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(rowButtonSize)) {
        Icon(painterResource(icon), description, tint = tint, modifier = Modifier.size(20.dp))
    }
}
