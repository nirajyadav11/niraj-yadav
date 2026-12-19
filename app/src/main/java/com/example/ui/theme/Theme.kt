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
data class CampusStatusColors(
    val present: Color,
    val presentContainer: Color,
    val absent: Color,
    val absentContainer: Color,
    val late: Color,
    val lateContainer: Color,
    val excused: Color,
    val excusedContainer: Color,
    val divider: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color
)

private val LightCampusStatusColors = CampusStatusColors(
    present = StatusPresentLight,
    presentContainer = StatusPresentBgLight,
    absent = StatusAbsentLight,
    absentContainer = StatusAbsentBgLight,
    late = StatusLateLight,
    lateContainer = StatusLateBgLight,
    excused = StatusExcusedLight,
    excusedContainer = StatusExcusedBgLight,
    divider = HairlineWarm,
    heroScrimStart = Color(0xE8102C2A),
    heroScrimEnd = Color(0x55102C2A)
)

private val DarkCampusStatusColors = CampusStatusColors(
    present = StatusPresentDark,
    presentContainer = StatusPresentBgDark,
    absent = StatusAbsentDark,
    absentContainer = StatusAbsentBgDark,
    late = StatusLateDark,
    lateContainer = StatusLateBgDark,
    excused = StatusExcusedDark,
    excusedContainer = StatusExcusedBgDark,
    divider = HairlineDark,
    heroScrimStart = Color(0xEE0B1716),
    heroScrimEnd = Color(0x660B1716)
)

val LocalCampusColors = staticCompositionLocalOf { LightCampusStatusColors }

private val DarkColorScheme = darkColorScheme(
    primary = MistTealDark,
    onPrimary = Color(0xFF0A2422),
    primaryContainer = MistTealContainerDark,
    onPrimaryContainer = Color(0xFFCDE9E4),
    secondary = TerracottaDarkTheme,
    onSecondary = Color(0xFF3E180A),
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = Color(0xFFFFD8C8),
    tertiary = GoldDarkTheme,
    onTertiary = Color(0xFF372604),
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = Color(0xFFFBE1A4),
    background = StudyCharcoal,
    onBackground = WarmIvoryText,
    surface = StudySurface,
    onSurface = WarmIvoryText,
    surfaceVariant = StudyElevated,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLowest = Color(0xFF0A1211),
    surfaceContainerLow = StudySurface,
    surfaceContainer = StudyElevated,
    surfaceContainerHigh = StudyContainerHigh,
    surfaceContainerHighest = Color(0xFF2D4542),
    outline = HairlineDark,
    outlineVariant = Color(0xFF243533),
    error = StatusAbsentDark,
    onError = Color(0xFF3E0A06),
    errorContainer = StatusAbsentBgDark,
    onErrorContainer = Color(0xFFFFD6D1)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestTeal,
    onPrimary = ParchmentLight,
    primaryContainer = SageMist,
    onPrimaryContainer = Color(0xFF0D2E2C),
    secondary = TerracottaBrick,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = TerracottaDark,
    tertiary = AcademicGold,
    onTertiary = Color.White,
    tertiaryContainer = AcademicGoldSoft,
    onTertiaryContainer = AcademicGoldDark,
    background = ParchmentLight,
    onBackground = DeepPineText,
    surface = ParchmentSurface,
    onSurface = DeepPineText,
    surfaceVariant = ParchmentElevated,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ParchmentSurface,
    surfaceContainerLow = ParchmentLight,
    surfaceContainer = ParchmentElevated,
    surfaceContainerHigh = ParchmentContainerHigh,
    surfaceContainerHighest = Color(0xFFE3DACB),
    outline = HairlineWarm,
    outlineVariant = Color(0xFFEBE3D6),
    error = StatusAbsentLight,
    onError = Color.White,
    errorContainer = StatusAbsentBgLight,
    onErrorContainer = Color(0xFF5D130E)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ScholarsHQTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val campusColors = if (darkTheme) DarkCampusStatusColors else LightCampusStatusColors

    CompositionLocalProvider(LocalCampusColors provides campusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
