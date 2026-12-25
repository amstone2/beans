package org.beans.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CoffeeLightColorScheme = lightColorScheme(
    primary = Color(0xFF6F4E37),
    onPrimary = Color(0xFFFFF8F0),
    primaryContainer = Color(0xFFE8D5C4),
    onPrimaryContainer = Color(0xFF2C1810),
    secondary = Color(0xFF8D6E63),
    onSecondary = Color(0xFFFFF8F0),
    background = Color(0xFFFFFBF7),
    onBackground = Color(0xFF2C1810),
    surface = Color(0xFFFFF8F0),
    onSurface = Color(0xFF2C1810),
    surfaceVariant = Color(0xFFEDE0D4),
    onSurfaceVariant = Color(0xFF2C1810),
    secondaryContainer = Color(0xFFE8D5C4),
    onSecondaryContainer = Color(0xFF2C1810),
    surfaceContainerHigh = Color(0xFFF3E7DB),
    surfaceContainerHighest = Color(0xFFF3E7DB),
    outlineVariant = Color(0xFFCBB5A3),
)

private val CoffeeDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC4A882),
    onPrimary = Color(0xFF1A1210),
    primaryContainer = Color(0xFF4A3428),
    onPrimaryContainer = Color(0xFFFFF8F0),
    secondary = Color(0xFFA1887F),
    onSecondary = Color(0xFF1A1210),
    background = Color(0xFF1A1210),
    onBackground = Color(0xFFF5EDE4),
    surface = Color(0xFF231815),
    onSurface = Color(0xFFF5EDE4),
    surfaceVariant = Color(0xFF3E2C24),
    onSurfaceVariant = Color(0xFFF5EDE4),
    secondaryContainer = Color(0xFF5C4233),
    onSecondaryContainer = Color(0xFFFFF8F0),
    surfaceContainerHigh = Color(0xFF33251F),
    surfaceContainerHighest = Color(0xFF33251F),
    outlineVariant = Color(0xFF5C4A40),
)

@Composable
fun CoffeeTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) CoffeeDarkColorScheme else CoffeeLightColorScheme,
        content = content,
    )
}
