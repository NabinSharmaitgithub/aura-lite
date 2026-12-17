package com.aura.aura_ui.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.aura.aura_ui.presentation.components.rememberMonoScheme

// ============================================================================
// AURA WARM — legacy name, now the Liquid Glass aurora palette.
//
// The canvas is the pearl (light) / charcoal (dark) aurora field the glass
// floats over; hero surfaces are smoked glass; blood red is still reserved
// for the live/attention dot. Theme-aware (light + dark). See Glass.kt.
// ============================================================================

data class WarmScheme(
    val isDark: Boolean,
    // page canvas (subtle, used app-wide by the scaffold)
    val canvasTop: Color,
    val canvasBottom: Color,
    // rich Home background
    val homeTop: Color,
    val homeMid: Color,
    val homeBottom: Color,
    // bold primary "hero" card
    val heroA: Color,
    val heroB: Color,
    val onHero: Color,
    val onHeroDim: Color,
    // frosted secondary cards
    val card: Color,
    val cardBorder: Color,
    // text on warm canvas
    val textPrimary: Color,
    val textSecondary: Color,
    // circular icon buttons on canvas
    val iconButton: Color,
    val iconButtonContent: Color,
    val blood: Color,
)

private val WarmLight = WarmScheme(
    isDark = false,
    // Capsule redesign (2026-07-10): the app-wide canvas is the greige field.
    canvasTop = Color(0xFFF6F4F0),
    canvasBottom = Color(0xFFEFEEEB),
    homeTop = Color(0xFFF6F4F0),
    homeMid = Color(0xFFE9E7E2),
    homeBottom = Color(0xFFDCD9D2),
    heroA = Color(0xFF2A2A2C),
    heroB = Color(0xFF050506),
    onHero = Color(0xFFFFFFFF),
    onHeroDim = Color(0xFFA0A09A),
    card = Color(0x8CFFFFFF),          // frosted peach over the gradient
    cardBorder = Color(0x8CFFFFFF),
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF6B6B68),
    iconButton = Color(0xE6FFFFFF),
    iconButtonContent = Color(0xFF111111),
    blood = Mono.Blood,
)

private val WarmDark = WarmScheme(
    isDark = true,
    // Capsule redesign (2026-07-10): charcoal canvas, no red cast.
    canvasTop = Color(0xFF101013),
    canvasBottom = Color(0xFF0A0A0C),
    homeTop = Color(0xFF101013),
    homeMid = Color(0xFF141419),
    homeBottom = Color(0xFF1A1C22),
    heroA = Color(0x33FFFFFF),
    heroB = Color(0x14FFFFFF),
    onHero = Color(0xFFFFFFFF),
    onHeroDim = Color(0xFFA0A09A),
    card = Color(0x14FFFFFF),
    cardBorder = Color(0x33FFFFFF),
    textPrimary = Color(0xFFF2F2EF),
    textSecondary = Color(0xFFA0A09A),
    iconButton = Color(0x1AFFFFFF),
    iconButtonContent = Color(0xFFF2F2EF),
    blood = Mono.Blood,
)

@Composable
fun rememberWarmScheme(): WarmScheme = if (rememberMonoScheme().isDark) WarmDark else WarmLight

/** Subtle warm canvas gradient used behind every screen (via AuraScreenScaffold). */
fun WarmScheme.canvasBrush(): Brush = Brush.verticalGradient(listOf(canvasTop, canvasBottom))

/** The rich Home background gradient (cream → peach → coral). */
fun WarmScheme.homeBrush(): Brush = Brush.verticalGradient(listOf(homeTop, homeMid, homeBottom))

/** The bold primary-card gradient (coral → brick, AURA's red family). */
fun WarmScheme.heroBrush(): Brush = Brush.linearGradient(listOf(heroA, heroB))
