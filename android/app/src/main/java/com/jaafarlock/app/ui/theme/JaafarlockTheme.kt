package com.jaafarlock.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.AppearanceMode
import com.jaafarlock.app.core.model.ThemeId

@Immutable
data class JaafarColors(
    val isDark: Boolean,
    val isOled: Boolean,
    val bgBase: Color,
    val aurora1: Color,
    val aurora2: Color,
    val aurora3: Color,
    val glassBg: Color,
    val glassBgStrong: Color,
    val glassBgSubtle: Color,
    val glassBorder: Color,
    val glassSpecular: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accent2: Color,
    val accentInk: Color,
    val danger: Color,
    val success: Color,
    val warning: Color
)

val LocalJaafarColors = staticCompositionLocalOf {
    buildPalette(ThemeId.LIQUID_GLASS, AppearanceMode.DARK)
}

fun buildPalette(theme: ThemeId, mode: AppearanceMode): JaafarColors {
    val (accentDark, accent2Dark, inkDark, a1, a2, a3) = when (theme) {
        ThemeId.LIQUID_GLASS -> Hex6(Color(0xFF5FA8FF), Color(0xFF8CE4FF), Color(0xFF041326), Color(0x6B5FA8FF), Color(0x47B4D2FF), Color(0x476EEEF0))
        ThemeId.AURORA -> Hex6(Color(0xFF53F0BE), Color(0xFF9D7BFF), Color(0xFF041D15), Color(0x6B34EBB2), Color(0x618A5CFF), Color(0x5238BDF8))
        ThemeId.OBSIDIAN -> Hex6(Color(0xFFE5E7EC), Color(0xFF9CA3AF), Color(0xFF0B0D11), Color(0x2BBEC6D6), Color(0x2B707684), Color(0x1AE6EAF2))
        ThemeId.CHAMPAGNE -> Hex6(Color(0xFFF3C4A4), Color(0xFFE79BB5), Color(0xFF27130D), Color(0x61F3C4A4), Color(0x57E79BB5), Color(0x3DFFE0B2))
        ThemeId.SAPPHIRE -> Hex6(Color(0xFF5F9BFF), Color(0xFF4F46E5), Color(0xFF051029), Color(0x702D6CFF), Color(0x5C4F46E5), Color(0x3D38BDF8))
        ThemeId.EMERALD -> Hex6(Color(0xFF3ED598), Color(0xFF10B981), Color(0xFF031F16), Color(0x6610B981), Color(0x66047857), Color(0x386EE7B7))
    }

    return when (mode) {
        AppearanceMode.LIGHT -> {
            val (lightAccent, lightAccent2) = when (theme) {
                ThemeId.OBSIDIAN -> Color(0xFF1E2430) to Color(0xFF525D73)
                ThemeId.CHAMPAGNE -> Color(0xFFB86C52) to Color(0xFFB95E82)
                ThemeId.EMERALD -> Color(0xFF0F766E) to Color(0xFF059669)
                ThemeId.AURORA -> Color(0xFF0F9B7D) to Color(0xFF6D4AFF)
                else -> accentDark to accent2Dark
            }
            JaafarColors(
                isDark = false,
                isOled = false,
                bgBase = Color(0xFFF4F7FB),
                aurora1 = a1.copy(alpha = 0.28f),
                aurora2 = a2.copy(alpha = 0.22f),
                aurora3 = a3.copy(alpha = 0.18f),
                glassBg = Color(0xB8FFFFFF),
                glassBgStrong = Color(0xEBFFFFFF),
                glassBgSubtle = Color(0x75FFFFFF),
                glassBorder = Color(0xCCFFFFFF),
                glassSpecular = Color(0xFFFFFFFF),
                textPrimary = Color(0xF00C121E),
                textSecondary = Color(0xAD1C263A),
                textMuted = Color(0x7A2D3A52),
                accent = lightAccent,
                accent2 = lightAccent2,
                accentInk = Color.White,
                danger = Color(0xFFE11D48),
                success = Color(0xFF059669),
                warning = Color(0xFFB45309)
            )
        }
        AppearanceMode.DARK -> JaafarColors(
            isDark = true,
            isOled = false,
            bgBase = Color(0xFF070B12),
            aurora1 = a1,
            aurora2 = a2,
            aurora3 = a3,
            glassBg = Color(0x16FFFFFF),
            glassBgStrong = Color(0xCC141A26),
            glassBgSubtle = Color(0x0EFFFFFF),
            glassBorder = Color(0x2BFFFFFF),
            glassSpecular = Color(0x5CFFFFFF),
            textPrimary = Color(0xF5FFFFFF),
            textSecondary = Color(0xADEBF1FF),
            textMuted = Color(0x75DCE6FA),
            accent = accentDark,
            accent2 = accent2Dark,
            accentInk = inkDark,
            danger = Color(0xFFFF6B7A),
            success = Color(0xFF5CE6A0),
            warning = Color(0xFFFFD166)
        )
        AppearanceMode.OLED -> JaafarColors(
            isDark = true,
            isOled = true,
            bgBase = Color(0xFF000000),
            aurora1 = accentDark.copy(alpha = 0.14f),
            aurora2 = accent2Dark.copy(alpha = 0.11f),
            aurora3 = Color.Transparent,
            glassBg = Color(0x0CFFFFFF),
            glassBgStrong = Color(0xEB08080A),
            glassBgSubtle = Color(0x07FFFFFF),
            glassBorder = Color(0x1FFFFFFF),
            glassSpecular = Color(0x3DFFFFFF),
            textPrimary = Color(0xF5FFFFFF),
            textSecondary = Color(0xB3EBF1FF),
            textMuted = Color(0x7ADCE6FA),
            accent = accentDark,
            accent2 = accent2Dark,
            accentInk = inkDark,
            danger = Color(0xFFFF6B7A),
            success = Color(0xFF5CE6A0),
            warning = Color(0xFFFFD166)
        )
    }
}

private data class Hex6(
    val accent: Color,
    val accent2: Color,
    val ink: Color,
    val a1: Color,
    val a2: Color,
    val a3: Color
)

@Composable
fun JaafarlockTheme(
    themeId: ThemeId,
    appearanceMode: AppearanceMode,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val target = buildPalette(themeId, appearanceMode)
    val bg by animateColorAsState(target.bgBase, tween(340), label = "bg")
    val accent by animateColorAsState(target.accent, tween(340), label = "accent")
    val accent2 by animateColorAsState(target.accent2, tween(340), label = "accent2")
    val textPrimary by animateColorAsState(target.textPrimary, tween(260), label = "text")
    val animated = target.copy(bgBase = bg, accent = accent, accent2 = accent2, textPrimary = textPrimary)

    val dir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalJaafarColors provides animated,
        LocalLayoutDirection provides dir
    ) {
        content()
    }
}
