package app.satchel.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colour tokens. Placeholder values for Phase 0; Phase 1 replaces this file with code
 * generated from the design-token JSON (docs/PLAN.md §5.1). Original palette, not sampled
 * from any game.
 */
@Immutable
data class SatchelColors(
    val stoneDark: Color,
    val stone: Color,
    val stoneLight: Color,
    val mortar: Color,
    val parchment: Color,
    val ink: Color,
    val torchGlow: Color,
    val background: Color
)

val DefaultSatchelColors =
    SatchelColors(
        stoneDark = Color(0xFF2B2622),
        stone = Color(0xFF5A5148),
        stoneLight = Color(0xFF8A7F70),
        mortar = Color(0xFF1A1613),
        parchment = Color(0xFFE8D9B0),
        ink = Color(0xFF2A1C10),
        torchGlow = Color(0xFFF2A33A),
        background = Color(0xFF14110F)
    )
