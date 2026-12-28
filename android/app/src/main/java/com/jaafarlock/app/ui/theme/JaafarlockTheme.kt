package com.jaafarlock.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.jaafarlock.app.R
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.AppearanceMode
import com.jaafarlock.app.core.model.ThemeId

val JaafarFontFamily = FontFamily(
    Font(R.font.ibm_plex_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_arabic_bold, FontWeight.Bold)
)

private val JaafarTypography = Typography(
    displaySmall = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = JaafarFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Immutable
data class JaafarColors(
    val isDark: Boolean,
    val isOled: Boolean,
    val bgBase: Color,
    val bgElevated: Color,
    val aurora1: Color,
    val aurora2: Color,
    val aurora3: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassStrongTop: Color,
    val glassStrongBottom: Color,
    val glassSubtle: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val shadowColor: Color,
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
    val p = when (theme) {
        ThemeId.LIQUID_GLASS -> ThemeSpec(
            darkAccent = Color(0xFF5FB0FF), darkAccent2 = Color(0xFF8BE5FF), darkInk = Color(0xFF031224),
            lightAccent = Color(0xFF0A66E6), lightAccent2 = Color(0xFF0EA5E9),
            a1 = Color(0xFF3E8CFF), a2 = Color(0xFF7C8CFF), a3 = Color(0xFF2EDFE6),
            darkBg = Color(0xFF050810), lightBg = Color(0xFFEAF0F7)
        )
        ThemeId.AURORA -> ThemeSpec(
            darkAccent = Color(0xFF34EAB5), darkAccent2 = Color(0xFF9E7BFF), darkInk = Color(0xFF021C14),
            lightAccent = Color(0xFF059669), lightAccent2 = Color(0xFF6D28D9),
            a1 = Color(0xFF10B981), a2 = Color(0xFF7C3AED), a3 = Color(0xFF0EA5E9),
            darkBg = Color(0xFF04090C), lightBg = Color(0xFFEBF4F2)
        )
        ThemeId.OBSIDIAN -> ThemeSpec(
            darkAccent = Color(0xFFE8ECF2), darkAccent2 = Color(0xFF94A0B4), darkInk = Color(0xFF080A0E),
            lightAccent = Color(0xFF111827), lightAccent2 = Color(0xFF475569),
            a1 = Color(0xFF64748B), a2 = Color(0xFF334155), a3 = Color(0xFFCBD5E1),
            darkBg = Color(0xFF07080B), lightBg = Color(0xFFECEEF2)
        )
        ThemeId.CHAMPAGNE -> ThemeSpec(
            darkAccent = Color(0xFFF2BE98), darkAccent2 = Color(0xFFE88FAD), darkInk = Color(0xFF26120B),
            lightAccent = Color(0xFF9E5138), lightAccent2 = Color(0xFFA8426A),
            a1 = Color(0xFFE89F74), a2 = Color(0xFFD97399), a3 = Color(0xFFF5D2A6),
            darkBg = Color(0xFF0D0809), lightBg = Color(0xFFF4EFEA)
        )
        ThemeId.SAPPHIRE -> ThemeSpec(
            darkAccent = Color(0xFF5D9CFF), darkAccent2 = Color(0xFF6366F1), darkInk = Color(0xFF040F28),
            lightAccent = Color(0xFF1D4ED8), lightAccent2 = Color(0xFF4338CA),
            a1 = Color(0xFF2563EB), a2 = Color(0xFF4F46E5), a3 = Color(0xFF38BDF8),
            darkBg = Color(0xFF040712), lightBg = Color(0xFFEAEFF9)
        )
        ThemeId.EMERALD -> ThemeSpec(
            darkAccent = Color(0xFF32D596), darkAccent2 = Color(0xFF14B8A6), darkInk = Color(0xFF021D14),
            lightAccent = Color(0xFF047857), lightAccent2 = Color(0xFF0F766E),
            a1 = Color(0xFF059669), a2 = Color(0xFF0D9488), a3 = Color(0xFF6EE7B7),
            darkBg = Color(0xFF040B09), lightBg = Color(0xFFE9F3EE)
        )
    }

    return when (mode) {
        AppearanceMode.LIGHT -> JaafarColors(
            isDark = false,
            isOled = false,
            bgBase = p.lightBg,
            bgElevated = Color.White,
            aurora1 = p.a1.copy(alpha = 0.24f),
            aurora2 = p.a2.copy(alpha = 0.20f),
            aurora3 = p.a3.copy(alpha = 0.16f),
            glassFillTop = Color(0xE6FFFFFF),
            glassFillBottom = Color(0xC2FFFFFF),
            glassStrongTop = Color(0xFAFFFFFF),
            glassStrongBottom = Color(0xEBFFFFFF),
            glassSubtle = Color(0x140F172A),
            glassBorderTop = Color(0xFFFFFFFF),
            glassBorderBottom = Color(0x1F0F172A),
            shadowColor = Color(0x180F172A),
            textPrimary = Color(0xFF0B101C),
            textSecondary = Color(0xFF445066),
            textMuted = Color(0xFF6B788E),
            accent = p.lightAccent,
            accent2 = p.lightAccent2,
            accentInk = Color.White,
            danger = Color(0xFFD92D4A),
            success = Color(0xFF047857),
            warning = Color(0xFFB45309)
        )
        AppearanceMode.DARK -> JaafarColors(
            isDark = true,
            isOled = false,
            bgBase = p.darkBg,
            bgElevated = Color(0xFF101622),
            aurora1 = p.a1.copy(alpha = 0.40f),
            aurora2 = p.a2.copy(alpha = 0.34f),
            aurora3 = p.a3.copy(alpha = 0.22f),
            glassFillTop = Color(0x1FFFFFFF),
            glassFillBottom = Color(0x0DFFFFFF),
            glassStrongTop = Color(0xEB151B27),
            glassStrongBottom = Color(0xF20D121B),
            glassSubtle = Color(0x14FFFFFF),
            glassBorderTop = Color(0x47FFFFFF),
            glassBorderBottom = Color(0x12FFFFFF),
            shadowColor = Color(0x52000000),
            textPrimary = Color(0xFFF6F8FC),
            textSecondary = Color(0xB8DDE5F2),
            textMuted = Color(0x7CB4C0D6),
            accent = p.darkAccent,
            accent2 = p.darkAccent2,
            accentInk = p.darkInk,
            danger = Color(0xFFFF6678),
            success = Color(0xFF46E6A0),
            warning = Color(0xFFFFCA57)
        )
        AppearanceMode.OLED -> JaafarColors(
            isDark = true,
            isOled = true,
            bgBase = Color(0xFF000000),
            bgElevated = Color(0xFF090A0D),
            aurora1 = p.a1.copy(alpha = 0.16f),
            aurora2 = p.a2.copy(alpha = 0.12f),
            aurora3 = Color.Transparent,
            glassFillTop = Color(0x14FFFFFF),
            glassFillBottom = Color(0x08FFFFFF),
            glassStrongTop = Color(0xF20B0C10),
            glassStrongBottom = Color(0xFA040507),
            glassSubtle = Color(0x10FFFFFF),
            glassBorderTop = Color(0x2EFFFFFF),
            glassBorderBottom = Color(0x0FFFFFFF),
            shadowColor = Color(0xCC000000),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xBDDCE4F0),
            textMuted = Color(0x80AAB6CC),
            accent = p.darkAccent,
            accent2 = p.darkAccent2,
            accentInk = p.darkInk,
            danger = Color(0xFFFF6678),
            success = Color(0xFF46E6A0),
            warning = Color(0xFFFFCA57)
        )
    }
}

private data class ThemeSpec(
    val darkAccent: Color,
    val darkAccent2: Color,
    val darkInk: Color,
    val lightAccent: Color,
    val lightAccent2: Color,
    val a1: Color,
    val a2: Color,
    val a3: Color,
    val darkBg: Color,
    val lightBg: Color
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
    val accent by animateColorAsState(target.accent, tween(320), label = "accent")
    val accent2 by animateColorAsState(target.accent2, tween(320), label = "accent2")
    val textPrimary by animateColorAsState(target.textPrimary, tween(260), label = "txt")
    val animated = target.copy(bgBase = bg, accent = accent, accent2 = accent2, textPrimary = textPrimary)

    val m3Scheme = if (target.isDark) {
        darkColorScheme(primary = accent, secondary = accent2, background = bg, surface = target.bgElevated, onBackground = textPrimary, onSurface = textPrimary)
    } else {
        lightColorScheme(primary = accent, secondary = accent2, background = bg, surface = target.bgElevated, onBackground = textPrimary, onSurface = textPrimary)
    }

    val dir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalJaafarColors provides animated,
        LocalLayoutDirection provides dir,
        LocalTextStyle provides TextStyle(fontFamily = JaafarFontFamily, color = textPrimary)
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = JaafarTypography,
            content = content
        )
    }
}
