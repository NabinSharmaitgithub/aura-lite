package com.aura.aura_ui.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aura.aura_ui.presentation.components.rememberMonoScheme

// ============================================================================
// CAPSULE — now rendered in Liquid Glass (see Glass.kt).
//
// Pearl aurora canvas, frosted glass cards, smoked-glass hero cards, and no
// colour accent: MONO black/white only, blood-red reserved for live/alarm.
// The floating glass capsule strip is the app's control element.
//
// Reference: user-supplied mockup (skipper-app style) + the Ivory&Onyx/Capsule
// brainstorm (visual companion, this date). Blood red (Mono.Blood) remains the
// overlay's semantic red; Capsule.accent is the app-side attention/brand color.
// ============================================================================

data class CapsuleScheme(
    val isDark: Boolean,
    // page
    val canvas: Color,          // greige field everything sits on
    val card: Color,            // white sheet cards
    val cardSoft: Color,        // recessed chip/icon wells inside cards
    val line: Color,            // hairline dividers/borders on canvas + cards
    // charcoal ("the dark card world")
    val char: Color,            // charcoal card top
    val charDeep: Color,        // charcoal card bottom
    val onChar: Color,          // primary text on charcoal
    val onCharDim: Color,       // secondary text on charcoal
    val charLine: Color,        // hairlines inside charcoal
    // text on canvas/cards
    val ink: Color,
    val sub: Color,
    // the one accent
    val accent: Color,
    val accentSoft: Color,      // soft field behind accent icons/badges
    val onAccent: Color,
    // hero gradient (peach light field inside the hero card)
    val heroCore: Color,
    val heroMid: Color,
    val heroEdge: Color,
    // capsule nav strip
    val capsule: Color,
    val onCapsule: Color,
    val onCapsuleDim: Color,
    // status
    val ok: Color,
)

private val CapsuleLight = CapsuleScheme(
    isDark = false,
    canvas = Color(0xFFF3F1EC),
    card = Color(0x8CFFFFFF),
    cardSoft = Color(0x59FFFFFF),
    line = Color(0x40FFFFFF),
    char = Color(0xE62A2A2C),
    charDeep = Color(0xE60A0A0C),
    onChar = Color(0xFFF5F5F2),
    onCharDim = Color(0xFF9C9C98),
    charLine = Color(0x1AFFFFFF),
    ink = Color(0xFF111111),
    sub = Color(0xFF6B6B68),
    accent = Color(0xFF111111),
    accentSoft = Color(0x59FFFFFF),
    onAccent = Color(0xFFFFFFFF),
    heroCore = Color(0xFFF2EFE9),
    heroMid = Color(0xFFD8DEE6),
    heroEdge = Color(0xFFB9CFE8),
    capsule = Color(0x8CFFFFFF),
    onCapsule = Color(0xFF111111),
    onCapsuleDim = Color(0xFF6B6B68),
    ok = Color(0xFF34C759),
)

// Dark theme keeps the same combined language, inverted: charcoal canvas,
// dark sheet cards, and the hero/peach light glowing FROM the dark.
private val CapsuleDark = CapsuleScheme(
    isDark = true,
    canvas = Color(0xFF0A0A0C),
    card = Color(0xD91A1A1E),
    cardSoft = Color(0xB82E2E33),
    line = Color(0x33FFFFFF),
    char = Color(0x33FFFFFF),
    charDeep = Color(0x14FFFFFF),
    onChar = Color(0xFFF5F5F2),
    onCharDim = Color(0xFF9C9C98),
    charLine = Color(0x1AFFFFFF),
    ink = Color(0xFFF2F2EF),
    sub = Color(0xFFA0A09A),
    accent = Color(0xFFFFFFFF),
    accentSoft = Color(0x1FFFFFFF),
    onAccent = Color(0xFF111111),
    heroCore = Color(0xFF3A3F4A),
    heroMid = Color(0xFF23262E),
    heroEdge = Color(0xFF14161A),
    capsule = Color(0xCC1A1A1E),
    onCapsule = Color(0xFFF5F5F2),
    onCapsuleDim = Color(0xFFA0A09A),
    ok = Color(0xFF34C759),
)

object Capsule {
    /** One radius language, softer than Mono's (reference uses large soft radii). */
    val ShapeHero = RoundedCornerShape(28.dp)
    val ShapeCard = RoundedCornerShape(24.dp)
    val ShapeChipWell = RoundedCornerShape(12.dp)
    val ShapePill = RoundedCornerShape(percent = 50)

    @Composable
    fun scheme(): CapsuleScheme = if (rememberMonoScheme().isDark) CapsuleDark else CapsuleLight
}

/** The peach hero field (warm core fading outward to canvas). */
fun CapsuleScheme.heroBrush(): Brush = Brush.radialGradient(
    colors = listOf(heroCore, heroMid, heroEdge),
)

/** Charcoal card field (subtle top-light like a lit slab). */
fun CapsuleScheme.charBrush(): Brush = Brush.verticalGradient(listOf(char, charDeep))
