package com.jaafarlock.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafarlock.app.core.i18n.JaafarStrings
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import kotlinx.coroutines.delay

/**
 * Calm Disguise screen ("App paused temporarily").
 * Secret reveal triggers:
 *   1. Long-press on OK button (700 ms)
 *   2. Triple-tap on the dialog title
 */
@Composable
fun DisguiseOverlay(
    strings: JaafarStrings,
    onRevealUnlock: () -> Unit,
    onDismissFake: () -> Unit
) {
    val c = LocalJaafarColors.current
    var holding by remember { mutableStateOf(false) }
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    val progress by animateFloatAsState(
        targetValue = if (holding) 1f else 0f,
        animationSpec = tween(durationMillis = if (holding) 700 else 120),
        label = "holdBar"
    )

    LaunchedEffect(holding) {
        if (holding) {
            delay(700L)
            holding = false
            onRevealUnlock()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (c.isDark) Color(0xEB07090D) else Color(0xEBE8ECF2)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(c.glassStrongTop, c.glassStrongBottom)))
                .border(0.9.dp, Brush.verticalGradient(listOf(c.glassBorderTop, c.glassBorderBottom)), RoundedCornerShape(28.dp))
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.disguiseTitle,
                color = c.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    val now = System.currentTimeMillis()
                    tapCount = if (now - lastTapMs < 900L) tapCount + 1 else 1
                    lastTapMs = now
                    if (tapCount >= 3) {
                        tapCount = 0
                        onRevealUnlock()
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.disguiseMsg,
                color = c.textSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(c.glassSubtle)
                    .border(0.85.dp, Brush.verticalGradient(listOf(c.glassBorderTop, c.glassBorderBottom)), RoundedCornerShape(15.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                holding = true
                                val released = tryAwaitRelease()
                                if (released && holding) {
                                    holding = false
                                    onDismissFake()
                                } else {
                                    holding = false
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .align(Alignment.CenterStart)
                        .background(c.accent.copy(alpha = 0.30f))
                )
                Text(
                    text = strings.disguiseOk,
                    color = c.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
