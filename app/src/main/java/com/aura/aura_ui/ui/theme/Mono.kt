package com.aura.aura_ui.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * MONO — "Monochrome plus a drop of blood", rendered in Liquid Glass.
 *
 * The identity is unchanged (black/white/warm grey, blood-red only as the
 * live/alarm accent); the surfaces are now frosted glass over an aurora
 * backdrop — see Glass.kt and design/liquid-glass/ for the approved mockups.
 * Every colour in the product comes from here. No raw hex anywhere else.
 */
object Mono {
    // Canvas / ink
    val Canvas = Color(0xFFF3F1EC)
    val CanvasHigh = Color(0xFFFFFFFF)
    val Outline = Color(0x59FFFFFF)
    val OutlineStrong = Color(0x8CFFFFFF)
    val TextPrimary = Color(0xFF111111)
    val TextSecondary = Color(0xFF6B6B68)
    val Ink = Color(0xFF0A0A0A)
    val InkSoft = Color(0xFF171717)
    val InkPressed = Color(0xFF262626)
    val TextOnInk = Color(0xFFF5F5F2)
    val TextOnInkDim = Color(0xFF9C9C98)
    val OutlineOnInk = Color(0xFF2E2E2B)
    val HairlineOnInk = Color(0x33FFFFFF)

    // Semantics — red is an alarm, never an accent.
    val Blood = Color(0xFFA31621)
    val BloodPressed = Color(0xFF7A1019)
    val BloodContainer = Color(0xFFFBEBEC)

    // The only green in the product.
    val ToggleGreen = Color(0xFF34C759)
    val ToggleTrackOff = Color(0xFFE4E4E1)
    val ToggleTrackOffDark = Color(0xFF3A3A3A)

    // Dark twin
    val CanvasDark = Color(0xFF0A0A0C)
    val CardDark = Color(0xD91A1A1E)
    val ChipDark = Color(0xB82E2E33)
    val OutlineDark = Color(0x33FFFFFF)
    val TextPrimaryDark = Color(0xFFF2F2EF)
    val TextSecondaryDark = Color(0xFFA0A09A)
    val BloodContainerDark = Color(0xFF2A0E11)

    // Spacing
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val ScreenH: Dp = 24.dp

    // Motion (milliseconds)
    const val MotionFast = 150
    const val MotionNormal = 220
    const val MotionSlow = 400

    // Shapes
    val ShapeCard = RoundedCornerShape(28.dp)
    val ShapeCardSmall = RoundedCornerShape(20.dp)
    val ShapeChip = RoundedCornerShape(14.dp)
    val ShapePill = RoundedCornerShape(999.dp)

    fun scheme(dark: Boolean = false): MonoScheme = if (dark) MonoScheme.Dark else MonoScheme.Light

    object Space {
        val xs: Dp = Mono.xs
        val sm: Dp = Mono.sm
        val md: Dp = Mono.md
        val lg: Dp = Mono.lg
        val xl: Dp = Mono.xl
        val xxl: Dp = Mono.xxl
    }
}

/** Semantic palette handed to every screen. */
@Immutable
data class MonoScheme(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val outline: Color,
    val outlineStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkPressed: Color,
    val textOnInk: Color,
    val textOnInkDim: Color,
    val outlineOnInk: Color,
    val blood: Color,
    val bloodPressed: Color,
    val bloodContainer: Color,
    val switchOn: Color,
    val switchOff: Color,
    val successDot: Color,
) {
    val chip: Color get() = if (isDark) Mono.ChipDark else Color(0x80FFFFFF)
    val chipContent: Color get() = textPrimary
    val card: Color get() = if (isDark) Mono.CardDark else Color(0xA6FFFFFF)
    val divider: Color get() = outline
    val accent: Color get() = ink

    companion object {
        val Light = MonoScheme(
            isDark = false,
            canvas = Mono.Canvas,
            surface = Color(0xA6FFFFFF),
            surfaceElevated = Color(0xC7FFFFFF),
            outline = Mono.Outline,
            outlineStrong = Mono.OutlineStrong,
            textPrimary = Mono.TextPrimary,
            textSecondary = Mono.TextSecondary,
            ink = Mono.Ink,
            inkSoft = Mono.InkSoft,
            inkPressed = Mono.InkPressed,
            textOnInk = Mono.TextOnInk,
            textOnInkDim = Mono.TextOnInkDim,
            outlineOnInk = Mono.OutlineOnInk,
            blood = Mono.Blood,
            bloodPressed = Mono.BloodPressed,
            bloodContainer = Mono.BloodContainer,
            switchOn = Mono.ToggleGreen,
            switchOff = Mono.ToggleTrackOff,
            successDot = Mono.ToggleGreen,
        )

        val Dark = MonoScheme(
            isDark = true,
            canvas = Mono.CanvasDark,
            surface = Mono.CardDark,
            surfaceElevated = Mono.ChipDark,
            outline = Mono.OutlineDark,
            outlineStrong = Mono.OutlineOnInk,
            textPrimary = Mono.TextPrimaryDark,
            textSecondary = Mono.TextSecondaryDark,
            ink = Mono.CanvasHigh,
            inkSoft = Mono.ChipDark,
            inkPressed = Mono.OutlineStrong,
            textOnInk = Mono.Ink,
            textOnInkDim = Mono.TextSecondary,
            outlineOnInk = Mono.Outline,
            blood = Mono.Blood,
            bloodPressed = Mono.BloodPressed,
            bloodContainer = Mono.BloodContainerDark,
            switchOn = Mono.ToggleGreen,
            switchOff = Mono.ToggleTrackOffDark,
            successDot = Mono.ToggleGreen,
        )
    }
}

val LocalMonoScheme = staticCompositionLocalOf { MonoScheme.Light }

/**
 * ARGB ints for the handful of platform surfaces (WebView, Canvas, InputMethod views) that
 * cannot take a Compose [Color]. Keeping the conversion here preserves the rule that no colour
 * literal lives outside this file.
 */
object MonoArgb {
    val canvas: Int = Mono.Canvas.toArgb()
    val ink: Int = Mono.Ink.toArgb()
    val textPrimary: Int = Mono.TextPrimary.toArgb()
    val textSecondary: Int = Mono.TextSecondary.toArgb()
    val textOnInk: Int = Mono.TextOnInk.toArgb()
    val textOnInkDim: Int = Mono.TextOnInkDim.toArgb()
    val blood: Int = Mono.Blood.toArgb()
    val hairlineOnInk: Int = Mono.HairlineOnInk.toArgb()
}

/** Radius tokens. */
object ShapeTokens {
    val Card: Dp = 28.dp
    val CardSmall: Dp = 20.dp
    val Chip: Dp = 14.dp
    val Pill: Dp = 100.dp
}
