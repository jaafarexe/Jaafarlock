package com.jaafarlock.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val c = LocalJaafarColors.current
    val inf = rememberInfiniteTransition(label = "aurora")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    Canvas(modifier = modifier.fillMaxSize().background(c.bgBase)) {
        val w = size.width
        val h = size.height
        val o1 = Offset(w * (0.85f + 0.08f * cos(phase)), h * (0.12f + 0.06f * sin(phase)))
        val o2 = Offset(w * (0.15f + 0.09f * sin(phase)), h * (0.82f + 0.06f * cos(phase)))
        val o3 = Offset(w * (0.72f + 0.05f * cos(phase * 1.4f)), h * (0.50f + 0.05f * sin(phase * 1.4f)))
        drawCircle(
            brush = Brush.radialGradient(listOf(c.aurora1, Color.Transparent), center = o1, radius = w * 0.9f),
            center = o1,
            radius = w * 0.9f
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(c.aurora2, Color.Transparent), center = o2, radius = w * 0.85f),
            center = o2,
            radius = w * 0.85f
        )
        if (!c.isOled) {
            drawCircle(
                brush = Brush.radialGradient(listOf(c.aurora3, Color.Transparent), center = o3, radius = w * 0.65f),
                center = o3,
                radius = w * 0.65f
            )
        }
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    strong: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalJaafarColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (strong) c.glassBgStrong else c.glassBg
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(c.glassSpecular, c.glassBorder, c.glassBorder.copy(alpha = 0.08f))),
                shape = shape
            ),
        content = content
    )
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = LocalJaafarColors.current
    val track by animateColorAsState(
        if (checked) c.accent else Color(0x55788296),
        tween(200),
        label = "swTrack"
    )
    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 18f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
        label = "swThumb"
    )
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 28.dp)
            .clip(CircleShape)
            .background(track)
            .border(1.dp, if (checked) Color.Transparent else c.glassBorder, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .offset(x = thumbOffset.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun PinDotsRow(
    length: Int,
    filled: Int,
    error: Boolean,
    shakeOffsetX: Float
) {
    val c = LocalJaafarColors.current
    Row(
        modifier = Modifier.graphicsLayer { translationX = shakeOffsetX },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { idx ->
            val active = idx < filled
            val scale by animateFloatAsState(
                if (active) 1.18f else 1f,
                spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                label = "dotScale"
            )
            val fillColor by animateColorAsState(
                when {
                    error -> c.danger
                    active -> c.accent
                    else -> Color.Transparent
                },
                tween(120),
                label = "dotColor"
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(fillColor)
                    .border(
                        1.5.dp,
                        when {
                            error -> c.danger
                            active -> c.accent
                            else -> c.textPrimary.copy(alpha = 0.45f)
                        },
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun AttemptOrbsRow(done: Int, total: Int, label: String) {
    val c = LocalJaafarColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total.coerceAtMost(20)) { idx ->
                val isDone = idx < done
                val scale by animateFloatAsState(
                    if (isDone) 1.18f else 1f,
                    spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
                    label = "orb"
                )
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (isDone) c.accent else c.glassBorder)
                )
            }
        }
        Text(text = label, color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LiquidGlassKeypad(
    enabled: Boolean,
    bioEnabled: Boolean,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onBiometric: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("bio", "0", "del")
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(13.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { key ->
                    when (key) {
                        "bio" -> KeypadActionKey(enabled = bioEnabled, onClick = onBiometric) {
                            Icon(Icons.Rounded.Fingerprint, contentDescription = "Biometric", modifier = Modifier.size(30.dp))
                        }
                        "del" -> KeypadActionKey(enabled = enabled, onClick = onDelete) {
                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete", modifier = Modifier.size(24.dp))
                        }
                        else -> KeypadDigitKey(digit = key, enabled = enabled, onPress = { onDigit(key) })
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitKey(digit: String, enabled: Boolean, onPress: () -> Unit) {
    val c = LocalJaafarColors.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (pressed) 0.90f else 1f,
        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessHigh),
        label = "keyScale"
    )
    Box(
        modifier = Modifier
            .size(76.dp)
            .scale(scale)
            .graphicsLayer { alpha = if (enabled) 1f else 0.35f }
            .clip(CircleShape)
            .background(if (pressed) c.accent.copy(alpha = 0.25f) else c.glassBg)
            .border(
                1.dp,
                Brush.verticalGradient(listOf(c.glassSpecular, c.glassBorder)),
                CircleShape
            )
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPress() // Response on pointer-down!
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            color = c.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun KeypadActionKey(enabled: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = LocalJaafarColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.90f else 1f, spring(dampingRatio = 0.8f), label = "ak")
    Box(
        modifier = Modifier
            .size(76.dp)
            .scale(scale)
            .graphicsLayer { alpha = if (enabled) 1f else 0.28f }
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides c.textPrimary
        ) {
            content()
        }
    }
}
