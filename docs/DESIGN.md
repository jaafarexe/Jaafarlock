# Jaafarlock — Design System Notes (Apple Design × Liquid Glass)

## Principles Applied
1. **Zero-latency response**: Every tactile key and glass pill reacts on `pointerdown` / `detectTapGestures(onPress)`, never waiting for click release.
2. **Physics & Springs**: Critically damped settling by default; subtle overshoot only for interactive switches, dots, and momentum feedback.
3. **Materials & Depth**: Translucent `backdrop-filter: blur(26px) saturate(185%)` layers with top specular hairline highlights (`inset 0 1px 0`).
4. **True OLED Mode**: Drops ambient background haze and sets pure `#000000` canvas for battery efficiency and maximum contrast.
5. **Multimodal Harmony**: Synthesized crystalline glass tones and haptics fire on the exact same frame as visual feedback.
6. **Accessibility**: Honors `prefers-reduced-motion`, `prefers-reduced-transparency`, and `prefers-contrast`, plus an explicit motion pause toggle.
7. **Optical Typography**: System font stack (zero CDN downloads), negative tracking on display headings, tabular numerals on countdown timers.

## 18 Theme Variants
Six palettes (`Liquid Glass`, `Aurora`, `Obsidian`, `Champagne`, `Sapphire`, `Emerald`) × three appearances (`Light`, `Dark`, `OLED #000000`).
