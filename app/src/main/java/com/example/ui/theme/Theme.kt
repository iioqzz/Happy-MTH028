package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudySemanticColors(
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val doubt: Color,
    val doubtContainer: Color,
    val concept: Color,
    val conceptContainer: Color,
    val mathSurface: Color,
    val cardBorder: Color,
    val heroStart: Color,
    val heroEnd: Color
)

private val LightStudySemanticColors = StudySemanticColors(
    correct = EmeraldCorrect,
    correctContainer = EmeraldContainer,
    wrong = CoralWrong,
    wrongContainer = CoralContainer,
    doubt = AmberDoubt,
    doubtContainer = AmberContainer,
    concept = VioletConcept,
    conceptContainer = VioletContainer,
    mathSurface = MathSurface,
    cardBorder = SubtleBorder,
    heroStart = CobaltLight,
    heroEnd = SkyCanvas
)

private val DarkStudySemanticColors = StudySemanticColors(
    correct = Color(0xFF4ADE80),
    correctContainer = Color(0xFF052E16),
    wrong = Color(0xFFF87171),
    wrongContainer = Color(0xFF450A0A),
    doubt = Color(0xFFFBBF24),
    doubtContainer = Color(0xFF451A03),
    concept = Color(0xFFA5B4FC),
    conceptContainer = Color(0xFF1E1B4B),
    mathSurface = DarkMathSurface,
    cardBorder = DarkBorder,
    heroStart = Color(0xFF1D4ED8),
    heroEnd = DarkCanvas
)

val LocalStudyColors = staticCompositionLocalOf { LightStudySemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = VioletConcept,
    onSecondary = Color.White,
    secondaryContainer = VioletContainer,
    onSecondaryContainer = Color(0xFF312E81),
    tertiary = AmberDoubt,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = SkyCanvas,
    onBackground = SlateInk,
    surface = PureCard,
    onSurface = SlateInk,
    surfaceVariant = MathSurface,
    onSurfaceVariant = SlateMuted,
    outline = SubtleBorder,
    error = CoralWrong,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = Color(0xFF062056),
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFA5B4FC),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkMathSurface,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun Mth028Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkStudySemanticColors else LightStudySemanticColors

    CompositionLocalProvider(LocalStudyColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
