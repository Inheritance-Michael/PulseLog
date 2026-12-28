package com.example.pulselog.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class PulseTokens(
    val mint: Color,
    val deepTeal: Color,
    val sky: Color,
    val amber: Color,
    val coral: Color,
    val peach: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val cardBorder: Color,
    val recessedSurface: Color,
    val pillSurface: Color,
    val moodVeryLow: Color,
    val moodLow: Color,
    val moodNeutral: Color,
    val moodHigh: Color,
    val moodVeryHigh: Color,
    val isDark: Boolean,
)

private val DarkPulseTokens = PulseTokens(
    mint = Color(0xFF9CF0D6),
    deepTeal = Color(0xFF0E4B45),
    sky = Color(0xFF4FD8F0),
    amber = Color(0xFFF5B83D),
    coral = Color(0xFFFF8A80),
    peach = Color(0xFFFFD9A8),
    dangerContainer = Color(0xFF9E1C22),
    onDangerContainer = Color(0xFFFFEBEE),
    cardBorder = Color(0xFF233037),
    recessedSurface = Color(0xFF0B1115),
    pillSurface = Color(0xFF1E282F),
    moodVeryLow = Color(0xFFFF6B6B),
    moodLow = Color(0xFFFFA94D),
    moodNeutral = Color(0xFFF5C445),
    moodHigh = Color(0xFF4ADE80),
    moodVeryHigh = Color(0xFF38BDF8),
    isDark = true,
)

private val LightPulseTokens = PulseTokens(
    mint = Color(0xFF0B6E5E),
    deepTeal = Color(0xFFCFF5EA),
    sky = Color(0xFF0B809A),
    amber = Color(0xFFB87400),
    coral = Color(0xFFD94A4A),
    peach = Color(0xFFB96A19),
    dangerContainer = Color(0xFFBA1A1A),
    onDangerContainer = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFD3DFDC),
    recessedSurface = Color(0xFFEAF1EF),
    pillSurface = Color(0xFFE1ECEA),
    moodVeryLow = Color(0xFFD94A4A),
    moodLow = Color(0xFFD97706),
    moodNeutral = Color(0xFFCA8A04),
    moodHigh = Color(0xFF16A34A),
    moodVeryHigh = Color(0xFF0284C7),
    isDark = false,
)

val LocalPulseTokens = staticCompositionLocalOf { DarkPulseTokens }

object PulseTheme {
    val tokens: PulseTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalPulseTokens.current
}

private val PulseDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9CF0D6),
    onPrimary = Color(0xFF042B22),
    primaryContainer = Color(0xFF0E4B45),
    onPrimaryContainer = Color(0xFF9CF0D6),
    secondary = Color(0xFF4FD8F0),
    onSecondary = Color(0xFF002730),
    secondaryContainer = Color(0xFF123640),
    onSecondaryContainer = Color(0xFF7BE3F6),
    tertiary = Color(0xFFF5B83D),
    onTertiary = Color(0xFF2B1C00),
    tertiaryContainer = Color(0xFF3E2E0A),
    onTertiaryContainer = Color(0xFFF8CF72),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3E0003),
    errorContainer = Color(0xFF9E1C22),
    onErrorContainer = Color(0xFFFFEBEE),
    background = Color(0xFF0B1013),
    onBackground = Color(0xFFF0F5F4),
    surface = Color(0xFF0B1013),
    onSurface = Color(0xFFF0F5F4),
    surfaceVariant = Color(0xFF1E282F),
    onSurfaceVariant = Color(0xFF8FA2A9),
    surfaceContainerLowest = Color(0xFF080C0F),
    surfaceContainerLow = Color(0xFF11181C),
    surfaceContainer = Color(0xFF151C21),
    surfaceContainerHigh = Color(0xFF1C252B),
    surfaceContainerHighest = Color(0xFF253139),
    outline = Color(0xFF3B4D56),
    outlineVariant = Color(0xFF233037),
)

private val PulseLightColorScheme = lightColorScheme(
    primary = Color(0xFF0B6E5E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFF5EA),
    onPrimaryContainer = Color(0xFF05382F),
    secondary = Color(0xFF0B809A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2F1F8),
    onSecondaryContainer = Color(0xFF003642),
    tertiary = Color(0xFFB87400),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEBC2),
    onTertiaryContainer = Color(0xFF3F2600),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF3F7F6),
    onBackground = Color(0xFF101A1D),
    surface = Color(0xFFF3F7F6),
    onSurface = Color(0xFF101A1D),
    surfaceVariant = Color(0xFFE1ECEA),
    onSurfaceVariant = Color(0xFF4E6268),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF3F1),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFE3EDEB),
    surfaceContainerHighest = Color(0xFFD5E2DF),
    outline = Color(0xFF6B7F85),
    outlineVariant = Color(0xFFD3DFDC),
)

private val PulseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val PulseTypography = Typography(
    displaySmall = TextStyle(fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
)

@Composable
fun PulseLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PulseDarkColorScheme else PulseLightColorScheme
    val tokens = if (darkTheme) DarkPulseTokens else LightPulseTokens

    CompositionLocalProvider(LocalPulseTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = PulseShapes,
            typography = PulseTypography,
            content = content,
        )
    }
}
