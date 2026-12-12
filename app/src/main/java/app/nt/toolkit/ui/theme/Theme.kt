package app.nt.toolkit.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import app.nt.toolkit.data.AccentColor
import app.nt.toolkit.data.SettingsStore
import app.nt.toolkit.data.ThemeMode

val NtMint = Color(0xFF41EAD4)
val NtSky = Color(0xFF59B8FF)
val NtViolet = Color(0xFFA78BFA)
val NtAmber = Color(0xFFFFC266)
val NtRose = Color(0xFFFF7EA8)
val NtDarkBg = Color(0xFF070B12)
val NtDarkSurface = Color(0xFF0D1521)
val NtDarkSurfaceVariant = Color(0xFF152132)
val NtText = Color(0xFFF4F8FF)
val NtMuted = Color(0xFF91A0B7)
val NtLine = Color(0x1FFFFFFF)

fun accentColor(accent: AccentColor): Color = when (accent) {
    AccentColor.MINT -> NtMint
    AccentColor.SKY -> NtSky
    AccentColor.VIOLET -> NtViolet
    AccentColor.AMBER -> NtAmber
    AccentColor.ROSE -> NtRose
}

private fun darkScheme(background: Color, surface: Color, accent: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color(0xFF031412),
    primaryContainer = accent.copy(alpha = 0.18f),
    onPrimaryContainer = accent,
    secondary = NtSky,
    onSecondary = Color(0xFF001D31),
    secondaryContainer = Color(0xFF0D2A40),
    onSecondaryContainer = Color(0xFFC6E7FF),
    tertiary = NtAmber,
    onTertiary = Color(0xFF2A1800),
    background = background,
    onBackground = NtText,
    surface = surface,
    onSurface = NtText,
    surfaceVariant = NtDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC4D1E4),
    outline = Color(0xFF35465D),
    outlineVariant = NtLine,
    error = Color(0xFFFF7A90),
    onError = Color(0xFF38000D),
    errorContainer = Color(0xFF4A1521),
    onErrorContainer = Color(0xFFFFD9E0)
)

private fun lightScheme(accent: AccentColor) = lightColorScheme(
    primary = when (accent) {
        AccentColor.MINT -> Color(0xFF007B6E)
        AccentColor.SKY -> Color(0xFF00659A)
        AccentColor.VIOLET -> Color(0xFF6546C8)
        AccentColor.AMBER -> Color(0xFF8B5B00)
        AccentColor.ROSE -> Color(0xFFA52C55)
    },
    onPrimary = Color.White,
    primaryContainer = accentColor(accent).copy(alpha = 0.22f),
    onPrimaryContainer = Color(0xFF10231F),
    secondary = Color(0xFF006874),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC6F0F5),
    onSecondaryContainer = Color(0xFF002025),
    tertiary = Color(0xFF7B5800),
    onTertiary = Color.White,
    background = Color(0xFFF4F8FC),
    onBackground = Color(0xFF101821),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101821),
    surfaceVariant = Color(0xFFEAF0F6),
    onSurfaceVariant = Color(0xFF4B5B6C),
    outline = Color(0xFFBAC6D3),
    outlineVariant = Color(0xFFDCE5EE),
    error = Color(0xFFB3263E),
    onError = Color.White,
    errorContainer = Color(0xFFFFD9E0),
    onErrorContainer = Color(0xFF41000E)
)

private val NtTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 44.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun NtTheme(settings: SettingsStore, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val background = when {
        settings.themeMode == ThemeMode.AMOLED -> Color.Black
        dark -> NtDarkBg
        else -> Color(0xFFF4F8FC)
    }
    val surface = when {
        settings.themeMode == ThemeMode.AMOLED -> Color(0xFF07090E)
        dark -> NtDarkSurface
        else -> Color.White
    }
    val accent = accentColor(settings.accent)
    val context = LocalContext.current
    val scheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark ->
            dynamicDarkColorScheme(context)
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            dynamicLightColorScheme(context)
        dark -> darkScheme(background, surface, accent)
        else -> lightScheme(settings.accent)
    }

    val view = LocalView.current
    SideEffect {
        runCatching {
            val activity = view.context as Activity
            val window = activity.window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = if (dark) Color.Transparent.toArgb() else Color(0xFFF4F8FC).toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NtTypography,
            content = content
        )
    }
}
