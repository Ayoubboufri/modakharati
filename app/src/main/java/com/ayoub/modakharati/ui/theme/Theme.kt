package com.ayoub.modakharati.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Final approved design (from the preview the user approved):
 * petrol blue #0C5B6E primary, amber #D97E06 accent, slate background #E8EDF2,
 * dark navy hero #0B2A3C, sharp cards (10dp), square buttons/inputs (6dp).
 * All numbers are formatted with Locale.US so digits are always Latin 1,2,3.
 */
val PetrolBlue = Color(0xFF0C5B6E)
val AmberAccent = Color(0xFFD97E06)
val SlateBackground = Color(0xFFE8EDF2)
val NavyHero = Color(0xFF0B2A3C)
val NavyHeroOn = Color(0xFFFFFFFF)
val GoldLine = Color(0xFFD97E06)

private val LightColors = lightColorScheme(
    primary = PetrolBlue,
    onPrimary = Color.White,
    secondary = AmberAccent,
    onSecondary = Color.White,
    tertiary = AmberAccent,
    background = SlateBackground,
    onBackground = Color(0xFF0B2A3C),
    surface = Color.White,
    onSurface = Color(0xFF0B2A3C),
    surfaceVariant = Color(0xFFDDE5EC),
    onSurfaceVariant = Color(0xFF44586A),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF3FA8BC),
    onPrimary = Color(0xFF06222B),
    secondary = AmberAccent,
    onSecondary = Color(0xFF2A1A00),
    tertiary = AmberAccent,
    background = Color(0xFF0B1B24),
    onBackground = Color(0xFFE8EDF2),
    surface = Color(0xFF122E3D),
    onSurface = Color(0xFFE8EDF2),
    surfaceVariant = Color(0xFF1E3A4A),
    onSurfaceVariant = Color(0xFFA9BCCB),
    error = Color(0xFFFF8A80)
)

/** Sharp cards (10dp), square controls (6dp) — the approved final shape. */
private val ModakharatiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(10.dp)
)

@Composable
fun ModakharatiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = ModakharatiShapes,
        content = content
    )
}
