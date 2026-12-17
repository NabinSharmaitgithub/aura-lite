package com.aura.aura_ui.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ============================================================================
// LIQUID GLASS — the AURA design language (approved mockups in
// design/liquid-glass/). MONO's identity survives intact — black, white and
// warm grey, blood-red only as the live/alarm accent, green only for
// toggles/live dots — but every flat surface becomes frosted liquid glass:
// translucent fill, a specular highlight along the top edge, a luminous
// gradient border with a faint iridescent refraction at the bottom, inner
// glow and a soft shadow, floating over an aurora backdrop.
//
// Native implementation on purpose: no new dependency and no toolchain
// upgrade (backdrop-blur libraries need a newer Kotlin/Compose than this
// project pins). The frost is faked with layered translucency over the
// aurora, which reads as glass on every device back to minSdk 26.
// ============================================================================

/** Faint iridescent tints that refract through glass edges — never content colour. */
object GlassIridescence {
    val Silver = Color(0xFFD8DEE6)
    val IcyBlue = Color(0xFFB9CFE8)
    val Blush = Color(0xFFE8CFC8)
    val Pearl = Color(0xFFF2EFE9)
}

/** Translucent glass fill: brighter at the top where light catches the edge. */
fun MonoScheme.glassBrush(strong: Boolean = false): Brush = if (isDark) {
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (strong) 0.16f else 0.11f),
            Color.White.copy(alpha = if (strong) 0.08f else 0.05f),
            Color.White.copy(alpha = if (strong) 0.05f else 0.03f),
        ),
    )
} else {
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (strong) 0.78f else 0.62f),
            Color.White.copy(alpha = if (strong) 0.58f else 0.44f),
            Color.White.copy(alpha = if (strong) 0.46f else 0.34f),
        ),
    )
}

/**
 * Smoked glass for hero surfaces — dark glass with light text in light
 * theme, bright lifted glass with dark text in dark theme (the mockups'
 * "AURA is ready" card inverts with the theme). Content on it uses
 * textOnInk / textOnInkDim in both twins.
 */
fun MonoScheme.smokedGlassBrush(): Brush = if (isDark) {
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.62f),
            Color.White.copy(alpha = 0.44f),
            Color.White.copy(alpha = 0.34f),
        ),
    )
} else {
    Brush.verticalGradient(
        listOf(
            Color(0xE61C1C1E),
            Color(0xD90A0A0C),
            Color(0xE6121214),
        ),
    )
}

/**
 * Luminous edge: bright specular line on top, fading down the sides into a
 * whisper of iridescent refraction along the bottom edge.
 */
fun MonoScheme.glassBorderBrush(): Brush = Brush.verticalGradient(
    listOf(
        Color.White.copy(alpha = if (isDark) 0.55f else 0.95f),
        Color.White.copy(alpha = if (isDark) 0.18f else 0.45f),
        GlassIridescence.IcyBlue.copy(alpha = if (isDark) 0.28f else 0.35f),
        GlassIridescence.Blush.copy(alpha = if (isDark) 0.20f else 0.28f),
    ),
)

/** Flat glass tint for places that take a single [Color] (Surface, chips). */
val MonoScheme.glassTint: Color
    get() = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.52f)

val MonoScheme.glassTintStrong: Color
    get() = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.72f)

/**
 * The one liquid-glass surface treatment. Apply before content padding:
 * shadow, clip, frosted gradient fill, gradient border, and a specular
 * highlight stroked just inside the top edge.
 */
fun Modifier.liquidGlass(
    scheme: MonoScheme,
    shape: Shape,
    strong: Boolean = false,
    elevation: Dp = 10.dp,
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = if (scheme.isDark) Color.Black else Color(0xFF8A8A92),
        spotColor = if (scheme.isDark) Color.Black else Color(0xFF8A8A92),
    )
    .clip(shape)
    .background(scheme.glassBrush(strong))
    .border(1.dp, scheme.glassBorderBrush(), shape)
    .specularHighlight(scheme, shape)

/** Smoked variant for hero cards (dark glass in light theme). */
fun Modifier.smokedGlass(
    scheme: MonoScheme,
    shape: Shape,
    elevation: Dp = 14.dp,
): Modifier = this
    .shadow(elevation = elevation, shape = shape, clip = false)
    .clip(shape)
    .background(scheme.smokedGlassBrush())
    .border(1.dp, scheme.glassBorderBrush(), shape)
    .specularHighlight(scheme, shape)

/** Glossy primary pill fill: black glass in light, white glass in dark. */
fun MonoScheme.glossyPillBrush(pressed: Boolean = false): Brush = if (isDark) {
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (pressed) 0.88f else 1f),
            Color(0xFFE9E9EC).copy(alpha = if (pressed) 0.88f else 1f),
        ),
    )
} else {
    Brush.verticalGradient(
        listOf(
            Color(0xFF2A2A2C).copy(alpha = if (pressed) 0.9f else 1f),
            Color(0xFF050506).copy(alpha = if (pressed) 0.9f else 1f),
        ),
    )
}

/** Specular top-edge highlight drawn over content, clipped to [shape]. */
private fun Modifier.specularHighlight(scheme: MonoScheme, shape: Shape): Modifier =
    this.drawWithContent {
        drawContent()
        val radius = when (shape) {
            is androidx.compose.foundation.shape.RoundedCornerShape ->
                shape.topStart.toPx(size, this)
            else -> size.minDimension / 2f
        }
        // Inner glow: a soft bright stroke just inside the edge, strongest
        // at the top where the light source sits.
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (scheme.isDark) 0.28f else 0.55f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = size.height * 0.45f,
            ),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = 1.5.dp.toPx()),
        )
    }

/**
 * The aurora backdrop every screen floats over: a pearl (light) or charcoal
 * (dark) field with large soft iridescent washes. Radial gradients fade to
 * transparent, so no blur pass is needed and it is cheap to draw once.
 */
@Composable
fun LiquidGlassBackdrop(
    scheme: MonoScheme,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (scheme.isDark) {
                        listOf(Color(0xFF101013), Color(0xFF0A0A0C), Color(0xFF121215))
                    } else {
                        listOf(Color(0xFFF6F4F0), Color(0xFFEFEEEB), Color(0xFFF3F1EC))
                    },
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            fun wash(center: Offset, radius: Float, color: Color, alpha: Float) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }
            val w = size.width
            val h = size.height
            val strength = if (scheme.isDark) 0.20f else 0.34f
            // Pearl/silver wash top-right, icy refraction mid-left,
            // blush warmth bottom-right, graphite depth bottom-left.
            wash(Offset(w * 0.92f, h * 0.04f), w * 0.95f, GlassIridescence.Pearl, strength)
            wash(Offset(w * 0.02f, h * 0.38f), w * 0.85f, GlassIridescence.IcyBlue, strength * 0.8f)
            wash(Offset(w * 0.98f, h * 0.78f), w * 0.9f, GlassIridescence.Blush, strength * 0.75f)
            wash(Offset(w * 0.08f, h * 0.98f), w * 0.95f, GlassIridescence.Silver, strength * 0.7f)
            wash(Offset(w * 0.55f, h * 0.55f), w * 0.7f, GlassIridescence.Pearl, strength * 0.45f)
        }
        content()
    }
}
