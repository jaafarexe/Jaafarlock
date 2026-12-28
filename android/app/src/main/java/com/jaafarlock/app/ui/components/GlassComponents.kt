package com.jaafarlock.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafarlock.app.R
import com.jaafarlock.app.core.model.AppearanceMode
import com.jaafarlock.app.core.model.ThemeId
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import com.jaafarlock.app.ui.theme.buildPalette
import kotlin.math.cos
import kotlin.math.sin

/**
 * Architectural ambient aurora backdrop.
 * Ultra-controlled silky light pools in Dark/Light; pure #000000 canvas in OLED mode.
 */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val c = LocalJaafarColors.current
    val inf = rememberInfiniteTransition(label = "aurora")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxSize().background(c.bgBase)) {
        val w = size.width
        val h = size.height
        val o1 = Offset(w * (0.88f + 0.08f * cos(phase)), h * (0.10f + 0.05f * sin(phase)))
        val o2 = Offset(w * (0.10f + 0.08f * sin(phase)), h * (0.86f + 0.05f * cos(phase)))
        val o3 = Offset(w * (0.52f + 0.06f * cos(phase * 1.2f)), h * (0.44f + 0.05f * sin(phase * 1.2f)))
        drawCircle(
            brush = Brush.radialGradient(listOf(c.aurora1, Color.Transparent), center = o1, radius = w * 0.92f),
            center = o1,
            radius = w * 0.92f
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(c.aurora2, Color.Transparent), center = o2, radius = w * 0.88f),
            center = o2,
            radius = w * 0.88f
        )
        if (!c.isOled) {
            drawCircle(
                brush = Brush.radialGradient(listOf(c.aurora3, Color.Transparent), center = o3, radius = w * 0.72f),
                center = o3,
                radius = w * 0.72f
            )
        }
        // Subtle top atmospheric sheen for hardware-like depth
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = if (c.isDark) 0.025f else 0.25f), Color.Transparent),
                startY = 0f,
                endY = h * 0.24f
            )
        )
    }
}

/**
 * Multi-layer Apple Liquid Glass surface:
 * - Soft contextual shadow (real dimension in Light mode & floating docks)
 * - Diagonal specular refraction sheen
 * - Precision gradient hairline border (bright top catch-light -> whisper-soft bottom edge)
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    strong: Boolean = false,
    accentGlow: Boolean = false,
    elevation: Dp = if (strong) 18.dp else 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalJaafarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (strong) {
        Brush.verticalGradient(listOf(c.glassStrongTop, c.glassStrongBottom))
    } else {
        Brush.linearGradient(
            colors = listOf(c.glassFillTop, c.glassFillBottom),
            start = Offset.Zero,
            end = Offset(600f, 600f)
        )
    }
    val borderBrush = if (accentGlow) {
        Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.78f), c.accent2.copy(alpha = 0.35f)))
    } else {
        Brush.verticalGradient(listOf(c.glassBorderTop, c.glassBorderBottom))
    }
    val shadowModifier = if (!c.isOled && elevation > 0.dp) {
        modifier.shadow(elevation = elevation, shape = shape, ambientColor = c.shadowColor, spotColor = c.shadowColor)
    } else modifier

    Box(
        modifier = shadowModifier
            .clip(shape)
            .background(fillBrush)
            .border(width = if (accentGlow) 1.3.dp else 0.85.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Flagship Jaafarlock 3D Liquid Glass padlock emblem (bundled offline drawable).
 */
@Composable
fun JaafarlockEmblem(
    size: Dp = 44.dp,
    cornerRadius: Dp = 13.dp,
    showGlow: Boolean = false
) {
    val c = LocalJaafarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (showGlow) {
                    Modifier.shadow(22.dp, shape, ambientColor = c.accent.copy(alpha = 0.55f), spotColor = c.accent.copy(alpha = 0.55f))
                } else Modifier
            )
            .clip(shape)
            .border(0.9.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f))), shape)
    ) {
        Image(
            painter = painterResource(R.drawable.jaafarlock_emblem),
            contentDescription = "Jaafarlock",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

/**
 * Spring-animated segmented pill control (Light / Dark / OLED).
 */
@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalJaafarColors.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(c.glassSubtle)
            .border(0.85.dp, Brush.verticalGradient(listOf(c.glassBorderBottom, c.glassBorderTop.copy(alpha = 0.3f))), CircleShape)
            .padding(4.dp)
    ) {
        val segWidth = maxWidth / options.size.coerceAtLeast(1)
        val indicatorX by animateDpAsState(
            targetValue = segWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
            label = "segPill"
        )
        // Sliding spring capsule
        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .width(segWidth)
                .fillMaxHeight()
                .shadow(6.dp, CircleShape, ambientColor = c.shadowColor, spotColor = c.shadowColor)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(c.glassStrongTop, c.glassStrongBottom)))
                .border(0.8.dp, Brush.verticalGradient(listOf(c.glassBorderTop, c.glassBorderBottom)), CircleShape)
        )
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { idx, label ->
                val active = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (active) c.textPrimary else c.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Floating iOS 26 Liquid Glass Pill Dock with animated spring capsule indicator.
 */
data class DockItem(val label: String, val icon: ImageVector)

@Composable
fun FloatingGlassDock(
    items: List<DockItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalJaafarColors.current
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth().height(68.dp),
        cornerRadius = 34.dp,
        strong = true,
        elevation = 22.dp
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val pillWidth = maxWidth / items.size.coerceAtLeast(1)
            val pillX by animateDpAsState(
                targetValue = pillWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                label = "dockCapsule"
            )
            Box(
                modifier = Modifier
                    .offset(x = pillX)
                    .width(pillWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(c.accent.copy(alpha = if (c.isDark) 0.26f else 0.16f), c.accent2.copy(alpha = if (c.isDark) 0.14f else 0.08f))
                        )
                    )
                    .border(0.8.dp, c.accent.copy(alpha = if (c.isDark) 0.38f else 0.28f), CircleShape)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { idx, item ->
                    val active = idx == selectedIndex
                    val tint by animateColorAsState(if (active) c.textPrimary else c.textSecondary, tween(180), label = "dockTint")
                    val scale by animateFloatAsState(if (active) 1.04f else 1f, spring(dampingRatio = 0.72f), label = "dockScale")
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .scale(scale)
                            .clip(CircleShape)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(idx) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(item.icon, contentDescription = item.label, tint = if (active) c.accent else tint, modifier = Modifier.size(21.dp))
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 10.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Miniature phone-screen theme showcase card (much richer than a flat color box!).
 */
@Composable
fun MiniThemePreviewCard(
    themeId: ThemeId,
    appearanceMode: AppearanceMode,
    arabic: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalJaafarColors.current
    val preview = buildPalette(themeId, appearanceMode)
    val scale by animateFloatAsState(if (selected) 1.015f else 1f, spring(dampingRatio = 0.75f), label = "tScale")

    LiquidGlassCard(
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        cornerRadius = 22.dp,
        accentGlow = selected
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            // Miniature live phone canvas preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(preview.bgBase)
                    .border(0.8.dp, if (preview.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f), RoundedCornerShape(15.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        Brush.radialGradient(listOf(preview.aurora1, Color.Transparent), Offset(size.width * 0.85f, size.height * 0.15f), size.width * 0.85f),
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                        radius = size.width * 0.85f
                    )
                    drawCircle(
                        Brush.radialGradient(listOf(preview.aurora2, Color.Transparent), Offset(size.width * 0.15f, size.height * 0.90f), size.width * 0.80f),
                        center = Offset(size.width * 0.15f, size.height * 0.90f),
                        radius = size.width * 0.80f
                    )
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(preview.glassFillTop)
                            .border(0.6.dp, preview.glassBorderTop, RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(modifier = Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(Brush.linearGradient(listOf(preview.accent, preview.accent2))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = preview.accentInk, modifier = Modifier.size(9.dp))
                        }
                        Box(modifier = Modifier.height(5.dp).width(34.dp).clip(CircleShape).background(preview.textPrimary.copy(alpha = 0.65f)))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(4) { i ->
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (i < 2) preview.accent else preview.textMuted.copy(alpha = 0.4f))
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(preview.accent, preview.accent2))),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.height(4.dp).width(26.dp).clip(CircleShape).background(preview.accentInk.copy(alpha = 0.72f)))
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(c.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = c.accentInk, modifier = Modifier.size(13.dp))
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                Text(themeId.displayName, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (arabic) themeId.arDesc else themeId.enDesc, color = c.textSecondary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun GlassSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = LocalJaafarColors.current
    val track by animateColorAsState(if (checked) c.accent else c.glassSubtle, tween(200), label = "swT")
    val thumbX by animateDpAsState(if (checked) 20.dp else 0.dp, spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium), label = "swX")
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(track)
            .border(0.85.dp, if (checked) Color.Transparent else c.glassBorderTop.copy(alpha = 0.45f), CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .size(24.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun CircularCooldownRing(secondsLeft: Int, totalSeconds: Int, title: String, subtitle: String) {
    val c = LocalJaafarColors.current
    val fraction = if (totalSeconds > 0) (secondsLeft.toFloat() / totalSeconds).coerceIn(0f, 1f) else 0f
    val animFrac by animateFloatAsState(fraction, tween(900, easing = LinearEasing), label = "cdArc")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        LiquidGlassCard(cornerRadius = 26.dp, strong = true, accentGlow = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(c.glassSubtle, 0f, 360f, false, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(c.warning, -90f, 360f * animFrac, false, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Text("${secondsLeft}s", color = c.warning, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = c.textSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun BiometricPulseButton(onClick: () -> Unit, size: Dp = 104.dp) {
    val c = LocalJaafarColors.current
    val inf = rememberInfiniteTransition(label = "bioPulse")
    val pulse by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulseScale"
    )
    val alpha by inf.animateFloat(
        initialValue = 0.48f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulseAlpha"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.92f else 1f, spring(dampingRatio = 0.72f), label = "bp")

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size * 1.38f)) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulse)
                .clip(CircleShape)
                .border(1.5.dp, c.accent.copy(alpha = alpha), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(size)
                .scale(pressScale)
                .shadow(22.dp, CircleShape, ambientColor = c.accent.copy(alpha = 0.45f), spotColor = c.accent.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(c.accent.copy(alpha = 0.30f), c.accent2.copy(alpha = 0.14f))))
                .border(1.4.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), c.accent.copy(alpha = 0.45f))), CircleShape)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Fingerprint, contentDescription = "Fingerprint", tint = c.accent, modifier = Modifier.size(size * 0.50f))
        }
    }
}

@Composable
fun PinDotsRow(length: Int, filled: Int, error: Boolean, shakeOffsetX: Float) {
    val c = LocalJaafarColors.current
    Row(
        modifier = Modifier.graphicsLayer { translationX = shakeOffsetX },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { idx ->
            val active = idx < filled
            val scale by animateFloatAsState(if (active) 1.24f else 1f, spring(dampingRatio = 0.65f), label = "dS")
            val fill by animateColorAsState(when { error -> c.danger; active -> c.accent; else -> Color.Transparent }, tween(110), label = "dC")
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(fill)
                    .border(1.5.dp, when { error -> c.danger; active -> c.accent; else -> c.textPrimary.copy(alpha = 0.42f) }, CircleShape)
            )
        }
    }
}

@Composable
fun AttemptOrbsRow(done: Int, total: Int, label: String) {
    val c = LocalJaafarColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            repeat(total.coerceAtMost(20)) { idx ->
                val isDone = idx < done
                val scale by animateFloatAsState(if (isDone) 1.22f else 1f, spring(dampingRatio = 0.7f), label = "oS")
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (isDone) c.accent else c.glassSubtle)
                        .border(0.7.dp, if (isDone) c.accent else c.glassBorderTop.copy(alpha = 0.35f), CircleShape)
                )
            }
        }
        Text(text = label, color = c.textSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LiquidGlassKeypad(
    enabled: Boolean,
    bioEnabled: Boolean,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onBiometric: () -> Unit,
    keySize: Dp = 74.dp
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("bio", "0", "del")
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { key ->
                    when (key) {
                        "bio" -> KeypadActionKey(keySize, enabled = bioEnabled, onClick = onBiometric) {
                            Icon(Icons.Rounded.Fingerprint, contentDescription = "Biometric", modifier = Modifier.size(30.dp))
                        }
                        "del" -> KeypadActionKey(keySize, enabled = enabled, onClick = onDelete) {
                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete", modifier = Modifier.size(24.dp))
                        }
                        else -> KeypadDigitKey(keySize, digit = key, enabled = enabled, onPress = { onDigit(key) })
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitKey(size: Dp, digit: String, enabled: Boolean, onPress: () -> Unit) {
    val c = LocalJaafarColors.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh), label = "kS")
    val bgBrush = if (pressed) {
        Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.34f), c.accent2.copy(alpha = 0.22f)))
    } else {
        Brush.verticalGradient(listOf(c.glassFillTop, c.glassFillBottom))
    }
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .graphicsLayer { alpha = if (enabled) 1f else 0.30f }
            .shadow(if (!c.isOled) 8.dp else 0.dp, CircleShape, ambientColor = c.shadowColor, spotColor = c.shadowColor)
            .clip(CircleShape)
            .background(bgBrush)
            .border(0.9.dp, Brush.verticalGradient(listOf(c.glassBorderTop, c.glassBorderBottom)), CircleShape)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(onPress = {
                    pressed = true
                    onPress()
                    tryAwaitRelease()
                    pressed = false
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = digit, color = c.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun KeypadActionKey(size: Dp, enabled: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = LocalJaafarColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = 0.75f), label = "akS")
    Box(
        modifier = Modifier
            .size(size)
            .scale(scale)
            .graphicsLayer { alpha = if (enabled) 1f else 0.24f }
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides c.textPrimary) { content() }
    }
}
