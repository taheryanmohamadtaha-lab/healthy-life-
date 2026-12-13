package ir.healthylife.companion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val Vazir = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F7A5A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8D4),
    onPrimaryContainer = Color(0xFF16301D),
    secondary = Color(0xFF8A9A5B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE6CF),
    onSecondaryContainer = Color(0xFF3B3520),
    tertiaryContainer = Color(0xFFE3EAD6),
    background = Color(0xFFF8F3E6),
    onBackground = Color(0xFF1F2A22),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2A22),
    surfaceVariant = Color(0xFFEFEBDB),
    onSurfaceVariant = Color(0xFF495047),
    outlineVariant = Color(0xFFD9D4C2),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC7A5),
    onPrimary = Color(0xFF0F2A17),
    primaryContainer = Color(0xFF2F4A37),
    onPrimaryContainer = Color(0xFFD7E8D4),
    secondary = Color(0xFFC1CF93),
    secondaryContainer = Color(0xFF3A3A28),
    onSecondaryContainer = Color(0xFFEDE6CF),
    tertiaryContainer = Color(0xFF2A3A2E),
    background = Color(0xFF141A16),
    onBackground = Color(0xFFE6E3D6),
    surface = Color(0xFF1D241F),
    onSurface = Color(0xFFE6E3D6),
    surfaceVariant = Color(0xFF2A322C),
    onSurfaceVariant = Color(0xFFC4C9BD),
    outlineVariant = Color(0xFF3B443D),
    errorContainer = Color(0xFF5A2A27),
    onErrorContainer = Color(0xFFF9DEDC),
)

private fun Typography.withFont(f: FontFamily) = copy(
    displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f), headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f), bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)

@Composable
fun HlcTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = Typography().withFont(Vazir),
        content = content,
    )
}
