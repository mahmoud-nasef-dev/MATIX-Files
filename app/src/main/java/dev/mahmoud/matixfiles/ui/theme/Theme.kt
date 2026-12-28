package dev.mahmoud.matixfiles.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ───────────── MATIX Files Design Tokens (Liquid Glass / M3) ───────────── */

/** Whole-app UI style. MATIX Files royal is the only brand style. */
enum class UiStyle(val key: String, val label: String, val description: String) {
    MATIX("matix", "MATIX Files", "Royal blue, navy and cyan brand look with Lucide icons");

    companion object {
        // Legacy saved styles migrate to MATIX.
        fun fromKey(key: String?): UiStyle = MATIX
        fun isLegacy(key: String?): Boolean = !key.isNullOrBlank() && key != MATIX.key
        fun wasDualPane(key: String?): Boolean = key == "dual_pane"
    }
}

val LocalUiStyle = staticCompositionLocalOf { UiStyle.MATIX }

/** Dual-pane file view mode (two folders side by side). Not a UI style. */
val LocalDualPane = staticCompositionLocalOf { false }

/** True when the effective appearance (system/light/dark/AMOLED) is dark, in every UI style. */
val LocalVxDark = staticCompositionLocalOf { false }

/** True only for the AMOLED appearance (true-black surfaces), in every UI style. */
val LocalVxAmoled = staticCompositionLocalOf { false }

/** Foreground for text/icons drawn on a hero card (MATIX heroes use white). */
@Composable
fun heroForeground(): Color = Color.White

/** Official MATIX Files brand palette. */
object MatixColors {
    val Primary = Color(0xFF2563EB)
    val Navy = Color(0xFF0A1F44)
    val Cyan = Color(0xFF38BDF8)
    val LightBg = Color(0xFFF6F9FF)
    val DarkBg = Color(0xFF071426)
    val PrimaryBright = Color(0xFF3B82F6)
    val PrimarySoft = Color(0xFFDBEAFE)
    val SelectedBg = Color(0xFFEAF2FF)
    val MutedLight = Color(0xFF64748B)
    val MutedDark = Color(0xFF94A3B8)
}

object VxColor {
    val Primary = Color(0xFF1F5EFF)
    val PrimaryDark = Color(0xFF3171FF)
    val PrimaryGlow = Color(0xFF5B8CFF)
    val PrimaryGlowDark = Color(0xFF6CA2FF)
    val PrimaryDeep = Color(0xFF1447D6)
    val Violet = Color(0xFF7A5CFF)
    val HeroMid = Color(0xFF4148F5)
    val Sky = Color(0xFF2BBDF5)

    val Ink = Color(0xFF0A0C12)
    val Ink2 = Color(0xFF565E70)
    val Ink3 = Color(0xFF8A92A3)
    val Ink2Dark = Color(0xFFA6AEC0)
    val Ink3Dark = Color(0xFF6B7385)

    val BgGlassOff = Color(0xFFF5F7FB)
    val Surface2 = Color(0xFFF3F5FA)
    val SurfaceDark = Color(0xFF0B0D14)
    val Surface2Dark = Color(0xFF14171F)
    val Surface2Amoled = Color(0xFF06070B)

    val Success = Color(0xFF19C37D)
    val Warning = Color(0xFFF5A524)
    val Danger = Color(0xFFFF4D4F)

    // Category badge gradient stops (lightStop to base)
    val CatImages = Color(0xFFFF8FB6) to Color(0xFFFF4F8B)
    val CatVideos = Color(0xFFC39BFF) to Color(0xFF9B5CFF)
    val CatAudio = Color(0xFFFFC078) to Color(0xFFFF8A1F)
    val CatDocs = Color(0xFF7CCBFF) to Color(0xFF1FA2FF)
    val CatApks = Color(0xFF7BE3A8) to Color(0xFF1FC16B)
    val CatArchives = Color(0xFFFFD866) to Color(0xFFF5B301)
    val CatDownloads = Color(0xFF6FE3D4) to Color(0xFF12B8A6)
    val CatFolders = Color(0xFF5B8CFF) to Color(0xFF1F5EFF)
}

/** Legacy palette aliases kept for full compatibility across all screens. */
object VxPalette {
    val Blue = VxColor.Primary
    val BlueBright = VxColor.PrimaryDark
    val BlueDeep = VxColor.PrimaryDeep
    val Ink = VxColor.Ink
    val Navy900 = Color(0xFF000000)
    val Navy800 = VxColor.SurfaceDark
    val Navy700 = VxColor.Surface2Dark
    val Navy600 = Color(0xFF1E2433)
    val Mist = VxColor.BgGlassOff
    val Cloud = VxColor.Surface2
    val Slate = VxColor.Ink3
    val Success = VxColor.Success
    val Warning = VxColor.Warning
    val Danger = VxColor.Danger
}

object VxRadius {
    val Button = 16.dp
    val Tile = 20.dp
    val Card = 24.dp
    val Hero = 28.dp
    val Sheet = 32.dp
}

/** Spacing scale (4-pt grid). */
object VxSpace {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val screen = 16.dp
    val touch = 48.dp
}

@Immutable
data class VxStatus(
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val divider: Color
)

val LocalVxStatus = staticCompositionLocalOf {
    VxStatus(VxColor.Success, VxColor.Warning, VxColor.Danger, VxColor.Primary, VxColor.Ink.copy(alpha = 0.08f))
}

@Immutable
data class VxGlass(
    val blur: Dp,
    val bg: Color,
    val bgStrong: Color,
    val border: Color,
    val highlight: Color,
    val blobAlpha: Float
)




val GlassMatixLight = VxGlass(
    blur = 22.dp,
    bg = Color.White.copy(alpha = 0.66f),
    bgStrong = Color.White.copy(alpha = 0.88f),
    border = MatixColors.Primary.copy(alpha = 0.12f),
    highlight = Color.White.copy(alpha = 0.92f),
    blobAlpha = 0.30f
)

val GlassMatixDark = VxGlass(
    blur = 22.dp,
    bg = MatixColors.Cyan.copy(alpha = 0.07f),
    bgStrong = Color(0xFF0A1B33).copy(alpha = 0.86f),
    border = MatixColors.Cyan.copy(alpha = 0.20f),
    highlight = Color.White.copy(alpha = 0.12f),
    blobAlpha = 0.22f
)

val GlassMatixAmoled = VxGlass(
    blur = 22.dp,
    bg = MatixColors.Cyan.copy(alpha = 0.04f),
    bgStrong = Color.Black.copy(alpha = 0.90f),
    border = MatixColors.Cyan.copy(alpha = 0.16f),
    highlight = Color.White.copy(alpha = 0.08f),
    blobAlpha = 0.12f
)

// Glass tokens per MATIX appearance so the Liquid Glass toggle
// (translucent surfaces + ambient blobs) works in every appearance mode.









val LocalVxGlass = staticCompositionLocalOf { GlassMatixLight }




private val MatixLightScheme = lightColorScheme(
    primary = MatixColors.Primary,
    onPrimary = Color.White,
    primaryContainer = MatixColors.PrimarySoft,
    onPrimaryContainer = MatixColors.Navy,
    secondary = MatixColors.Navy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3ECFB),
    onSecondaryContainer = MatixColors.Navy,
    tertiary = MatixColors.Cyan,
    onTertiary = MatixColors.Navy,
    tertiaryContainer = Color(0xFFE0F4FE),
    onTertiaryContainer = Color(0xFF075985),
    background = MatixColors.LightBg,
    onBackground = MatixColors.Navy,
    surface = Color.White,
    onSurface = MatixColors.Navy,
    surfaceVariant = Color(0xFFE8F0FC),
    onSurfaceVariant = Color(0xFF4B5D7A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFDFF),
    surfaceContainer = Color(0xFFF0F5FF),
    surfaceContainerHigh = Color(0xFFE6EEFA),
    surfaceContainerHighest = Color(0xFFD9E6F7),
    outline = Color(0xFF8497B4),
    outlineVariant = MatixColors.Primary.copy(alpha = 0.12f),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    inverseSurface = MatixColors.Navy,
    inverseOnSurface = MatixColors.LightBg,
    inversePrimary = Color(0xFF93C5FD),
)

private val MatixDarkScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF14346E),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = MatixColors.Cyan,
    onSecondary = Color(0xFF04263C),
    secondaryContainer = Color(0xFF133A57),
    onSecondaryContainer = Color(0xFFD9F3FF),
    tertiary = MatixColors.Cyan,
    onTertiary = Color(0xFF04263C),
    tertiaryContainer = Color(0xFF0F344D),
    onTertiaryContainer = Color(0xFFD6F2FE),
    background = MatixColors.DarkBg,
    onBackground = Color(0xFFE6EEFC),
    surface = Color(0xFF0A1B33),
    onSurface = Color(0xFFE6EEFC),
    surfaceVariant = Color(0xFF11284A),
    onSurfaceVariant = Color(0xFF9FB4D4),
    surfaceContainerLowest = Color(0xFF040D1B),
    surfaceContainerLow = Color(0xFF07182F),
    surfaceContainer = Color(0xFF0B203D),
    surfaceContainerHigh = Color(0xFF10294C),
    surfaceContainerHighest = Color(0xFF17345F),
    outline = Color(0xFF5E7BA3),
    outlineVariant = MatixColors.Cyan.copy(alpha = 0.16f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF5F1410),
    errorContainer = Color(0xFF5C1D24),
    onErrorContainer = Color(0xFFFFDADA),
    inverseSurface = Color(0xFFE6EEFC),
    inverseOnSurface = MatixColors.Navy,
    inversePrimary = Color(0xFF1D4ED8),
)

private val MatixAmoledScheme = MatixDarkScheme.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color.Black,
    surfaceContainer = Color(0xFF040B16),
    surfaceContainerHigh = Color(0xFF081426),
    surfaceContainerHighest = Color(0xFF0E1F38),
    surfaceVariant = Color(0xFF081426),
    outlineVariant = MatixColors.Cyan.copy(alpha = 0.16f),
)









private val VxType = Typography(
    displaySmall = TextStyle(fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.3).sp),
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.56).sp),
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.33).sp),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.17).sp),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
)

val VxOverline = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)






val MatixShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VaultXTheme(mode: String, liquidGlass: Boolean = false, style: UiStyle = UiStyle.MATIX, dualPane: Boolean = false, content: @Composable () -> Unit) {
    // Appearance (system/light/dark/AMOLED) and Liquid Glass apply to MATIX.
    val amoled = mode == "amoled"
    val dark = when (mode) {
        "dark", "amoled" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val scheme = when {
        amoled -> MatixAmoledScheme
        dark -> MatixDarkScheme
        else -> MatixLightScheme
    }
    val glassOn = liquidGlass
    val glass = when {
        amoled -> GlassMatixAmoled
        dark -> GlassMatixDark
        else -> GlassMatixLight
    }
    val divider = if (dark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
    val status = VxStatus(
        VxColor.Success, VxColor.Warning, VxColor.Danger,
        if (dark) MatixColors.Cyan else MatixColors.Primary, divider
    )

    androidx.compose.runtime.CompositionLocalProvider(
        LocalVxStatus provides status,
        LocalLiquidGlass provides glassOn,
        LocalVxGlass provides glass,
        LocalUiStyle provides UiStyle.MATIX,
        LocalDualPane provides dualPane,
        LocalVxDark provides dark,
        LocalVxAmoled provides amoled
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = VxType,
            shapes = MatixShapes,
            content = content
        )
    }
}
