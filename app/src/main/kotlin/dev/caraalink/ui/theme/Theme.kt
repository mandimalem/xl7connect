package dev.caraalink.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.caraalink.connection.AppThemeMode

object ErtigaPalette {
    val Primary = Color(0xFF2563EB)
    val PrimaryDark = Color(0xFF1D4ED8)
    val Accent = Color(0xFF06B6D4)

    val BackgroundLight = Color(0xFFF7F8FA)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceSubtleLight = Color(0xFFEEF1F6)
    val BorderLight = Color(0xFFE2E6EE)
    val TextPrimaryLight = Color(0xFF171B24)
    val TextSecondaryLight = Color(0xFF697386)

    val BackgroundDark = Color(0xFF101318)
    val SurfaceDark = Color(0xFF191E26)
    val SurfaceSubtleDark = Color(0xFF222936)
    val BorderDark = Color(0xFF2A3342)
    val TextPrimaryDark = Color(0xFFF3F5F8)
    val TextSecondaryDark = Color(0xFFA0A8B5)

    val Success = Color(0xFF16A34A)
    val Warning = Color(0xFFD97706)
    val Error = Color(0xFFDC2626)
}

@Immutable
data class ErtigaColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val primaryDark: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
)

private val LightErtigaColors = ErtigaColors(
    isDark = false,
    background = ErtigaPalette.BackgroundLight,
    surface = ErtigaPalette.SurfaceLight,
    surfaceSubtle = ErtigaPalette.SurfaceSubtleLight,
    border = ErtigaPalette.BorderLight,
    textPrimary = ErtigaPalette.TextPrimaryLight,
    textSecondary = ErtigaPalette.TextSecondaryLight,
    primary = ErtigaPalette.Primary,
    primaryDark = ErtigaPalette.PrimaryDark,
    accent = ErtigaPalette.Accent,
    success = ErtigaPalette.Success,
    warning = ErtigaPalette.Warning,
    error = ErtigaPalette.Error,
)

private val DarkErtigaColors = ErtigaColors(
    isDark = true,
    background = ErtigaPalette.BackgroundDark,
    surface = ErtigaPalette.SurfaceDark,
    surfaceSubtle = ErtigaPalette.SurfaceSubtleDark,
    border = ErtigaPalette.BorderDark,
    textPrimary = ErtigaPalette.TextPrimaryDark,
    textSecondary = ErtigaPalette.TextSecondaryDark,
    primary = ErtigaPalette.Primary,
    primaryDark = ErtigaPalette.PrimaryDark,
    accent = ErtigaPalette.Accent,
    success = ErtigaPalette.Success,
    warning = ErtigaPalette.Warning,
    error = ErtigaPalette.Error,
)

val LocalErtigaColors = staticCompositionLocalOf { DarkErtigaColors }

private val LightMaterialScheme = lightColorScheme(
    primary = ErtigaPalette.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = ErtigaPalette.PrimaryDark,
    secondary = ErtigaPalette.Accent,
    onSecondary = Color.White,
    background = ErtigaPalette.BackgroundLight,
    onBackground = ErtigaPalette.TextPrimaryLight,
    surface = ErtigaPalette.SurfaceLight,
    onSurface = ErtigaPalette.TextPrimaryLight,
    surfaceVariant = ErtigaPalette.SurfaceSubtleLight,
    onSurfaceVariant = ErtigaPalette.TextSecondaryLight,
    outline = ErtigaPalette.BorderLight,
    error = ErtigaPalette.Error,
    onError = Color.White,
)

private val DarkMaterialScheme = darkColorScheme(
    primary = ErtigaPalette.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = ErtigaPalette.Accent,
    onSecondary = Color(0xFF002026),
    background = ErtigaPalette.BackgroundDark,
    onBackground = ErtigaPalette.TextPrimaryDark,
    surface = ErtigaPalette.SurfaceDark,
    onSurface = ErtigaPalette.TextPrimaryDark,
    surfaceVariant = ErtigaPalette.SurfaceSubtleDark,
    onSurfaceVariant = ErtigaPalette.TextSecondaryDark,
    outline = ErtigaPalette.BorderDark,
    error = ErtigaPalette.Error,
    onError = Color.White,
)

private val ErtigaTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

/** Compatibility tokens kept for secondary screens during migration. */
object Dash {
    val Background = ErtigaPalette.BackgroundDark
    val Tile = ErtigaPalette.SurfaceDark
    val TileBorder = ErtigaPalette.BorderDark
    val Track = ErtigaPalette.SurfaceSubtleDark
    val Teal = ErtigaPalette.Primary
    val Cyan = ErtigaPalette.Accent
    val Amber = ErtigaPalette.Warning
    val Orange = ErtigaPalette.Warning
    val Text = ErtigaPalette.TextPrimaryDark
    val Muted = ErtigaPalette.TextSecondaryDark
    val GlowTeal = Color(0xFF132238)
    val GlowAmber = Color(0xFF2A1D0A)
    val GlowIdle = Color(0xFF151C28)
}

@Composable
fun ErtigaConnectTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colors = if (darkTheme) DarkErtigaColors else LightErtigaColors
    val scheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalErtigaColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = ErtigaTypography,
            content = content,
        )
    }
}

@Composable
fun AaBridgeTheme(content: @Composable () -> Unit) {
    ErtigaConnectTheme(themeMode = AppThemeMode.SYSTEM, content = content)
}
