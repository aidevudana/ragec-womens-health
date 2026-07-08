package lk.ragec.womenshealth.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Teal reflects Ragec's clinical/medical identity, echoed from the earlier mockups.
val TealPrimary = Color(0xFF0F6E56)
val TealPrimaryContainer = Color(0xFFE1F5EE)
val CoralAccent = Color(0xFFD85A30)

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = Color(0xFF04342C),
    secondary = CoralAccent,
    background = Color(0xFFFAFAF8),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5DCAA5),
    onPrimary = Color(0xFF04342C),
    primaryContainer = Color(0xFF085041),
    onPrimaryContainer = Color(0xFFE1F5EE),
    secondary = Color(0xFFF0997B),
    background = Color(0xFF141412),
    surface = Color(0xFF1C1C1A)
)

// Serif for article titles/body — signals "this is written content," matching
// the editorial direction agreed on for the reading screens.
val ArticleFontFamily = FontFamily.Serif
val UiFontFamily = FontFamily.SansSerif

@Composable
fun RagecTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography.copy(
            headlineSmall = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = ArticleFontFamily,
                fontWeight = FontWeight.Medium
            ),
            titleLarge = MaterialTheme.typography.titleLarge.copy(
                fontFamily = ArticleFontFamily,
                fontWeight = FontWeight.Medium
            ),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = ArticleFontFamily,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.15
            )
        ),
        content = content
    )
}
