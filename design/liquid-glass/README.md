# Liquid Glass UI — approved mockups

Design reference for the Liquid Glass redesign (light + dark), approved
before implementation. The MONO identity is preserved — black, white and
warm grey, blood-red only as the live/alarm accent, green only for
toggles/live dots — rendered as frosted liquid glass over an aurora
backdrop: translucent surfaces, specular top-edge highlights, luminous
gradient borders with faint iridescent refraction, soft shadows, large
continuous corners, and a floating glass capsule navigation bar with a
brighter glass selected pill.

- `mockup-light.webp` — pearl aurora, white glass, glossy black Run pill.
- `mockup-dark.webp` — charcoal aurora, smoked glass, glossy white Run pill.

Implementation: `ui/theme/Glass.kt` (tokens, `liquidGlass`/`smokedGlass`
modifiers, `LiquidGlassBackdrop`), cascaded through the shared components
in `ui/components/` and `presentation/components/`. Native glass only — no
backdrop-blur dependency, so it works back to minSdk 26.
