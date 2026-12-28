package com.jaafarlock.app.service

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.jaafarlock.app.JaafarlockApp
import com.jaafarlock.app.core.crypto.ChallengeCrypto
import com.jaafarlock.app.core.i18n.ArabicStrings
import com.jaafarlock.app.core.i18n.EnglishStrings
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.GracePeriod
import com.jaafarlock.app.core.model.LockMode
import com.jaafarlock.app.core.model.LockedAppConfig
import com.jaafarlock.app.ui.components.AttemptOrbsRow
import com.jaafarlock.app.ui.components.AuroraBackdrop
import com.jaafarlock.app.ui.components.BiometricPulseButton
import com.jaafarlock.app.ui.components.CircularCooldownRing
import com.jaafarlock.app.ui.components.DisguiseOverlay
import com.jaafarlock.app.ui.components.JaafarlockEmblem
import com.jaafarlock.app.ui.components.LiquidGlassKeypad
import com.jaafarlock.app.ui.components.PinDotsRow
import com.jaafarlock.app.ui.components.RealAppIcon
import com.jaafarlock.app.ui.theme.JaafarlockTheme
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LockOverlayActivity : AppCompatActivity() {

    private var previewOnly: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        previewOnly = intent.getBooleanExtra(EXTRA_PREVIEW_ONLY, false)
        val targetPkg = intent.getStringExtra(EXTRA_PKG) ?: run { finish(); return }
        val app = application as JaafarlockApp
        val settings = app.vault.loadSettings()
        val initialConfig = app.vault.findApp(targetPkg) ?: run { finish(); return }
        val strings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

        WindowInsetsControllerCompat(window, window.decorView).apply {
            val light = settings.appearanceMode.name == "LIGHT"
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }

        setContent {
            JaafarlockTheme(settings.themeId, settings.appearanceMode, settings.language) {
                BackHandler {
                    if (previewOnly) finish() else goHomeAndFinish(app)
                }

                var cfg by remember { mutableStateOf(initialConfig) }
                var pin by remember { mutableStateOf("") }
                var isError by remember { mutableStateOf(false) }
                var cooldown by remember { mutableIntStateOf(0) }
                var cooldownTotal by remember { mutableIntStateOf(1) }
                var showDisguise by remember { mutableStateOf(cfg.mode == LockMode.DISGUISE) }
                val shake = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()

                val isChallenge = cfg.mode == LockMode.CHALLENGE
                val bioReady = isChallenge && cfg.attemptsDone >= cfg.targetAttempts

                LaunchedEffect(cooldown) {
                    if (cooldown > 0) {
                        delay(1000L)
                        cooldown -= 1
                        if (cooldown == 0) app.feedback.tap(6) else app.feedback.tick()
                    }
                }

                LaunchedEffect(bioReady) {
                    if (bioReady && !previewOnly) {
                        launchBiometric(strings.bioReady) { unlockAndFinish(app, cfg) }
                    }
                }

                if (showDisguise) {
                    DisguiseOverlay(
                        strings = strings,
                        onRevealUnlock = {
                            app.feedback.tap(6)
                            showDisguise = false
                            if (!previewOnly) {
                                launchBiometric(strings.gateSub) { unlockAndFinish(app, cfg) }
                            }
                        },
                        onDismissFake = {
                            if (previewOnly) finish() else goHomeAndFinish(app)
                        }
                    )
                } else {
                    val c = LocalJaafarColors.current
                    Box(modifier = Modifier.fillMaxSize()) {
                        AuroraBackdrop()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            // Top close button in preview or calm dismiss
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(18.dp)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(c.glassFillTop)
                                    .border(0.85.dp, c.glassBorderTop, CircleShape)
                                    .clickable { if (previewOnly) finish() else goHomeAndFinish(app) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = c.textPrimary, modifier = Modifier.size(18.dp))
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 28.dp)
                                ) {
                                    if (cfg.packageName.isNotEmpty()) {
                                        RealAppIcon(cfg.packageName, cfg.appName, size = 58.dp, cornerRadius = 16.dp)
                                    } else {
                                        JaafarlockEmblem(size = 58.dp, cornerRadius = 16.dp, showGlow = true)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.accent.copy(alpha = if (c.isDark) 0.18f else 0.12f))
                                            .border(0.8.dp, c.accent.copy(alpha = 0.42f), CircleShape)
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(strings.modeName(cfg.mode), color = c.accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(cfg.appName, color = c.textPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = when (cfg.mode) {
                                            LockMode.CHALLENGE -> strings.challengeSub
                                            LockMode.SCHEDULED -> strings.scheduledSub
                                            else -> strings.standardSub
                                        },
                                        color = c.textSecondary,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    if (!bioReady) {
                                        Spacer(Modifier.height(6.dp))
                                        PinDotsRow(length = 4, filled = pin.length, error = isError, shakeOffsetX = shake.value)
                                    }
                                    if (isChallenge) {
                                        Spacer(Modifier.height(4.dp))
                                        AttemptOrbsRow(
                                            done = cfg.attemptsDone,
                                            total = cfg.targetAttempts,
                                            label = strings.attemptOf(cfg.attemptsDone, cfg.targetAttempts, settings.language)
                                        )
                                    }
                                }

                                if (cooldown > 0) {
                                    CircularCooldownRing(
                                        secondsLeft = cooldown,
                                        totalSeconds = cooldownTotal,
                                        title = strings.cooldownWait,
                                        subtitle = strings.cooldownHint
                                    )
                                }

                                AnimatedContent(
                                    targetState = bioReady,
                                    transitionSpec = { (fadeIn(tween(240)) + scaleIn(tween(240), 0.92f)) togetherWith fadeOut(tween(180)) },
                                    label = "bioOrPad"
                                ) { showBio ->
                                    if (showBio) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(bottom = 14.dp)
                                        ) {
                                            BiometricPulseButton(
                                                onClick = {
                                                    if (previewOnly) {
                                                        app.feedback.success()
                                                        finish()
                                                    } else {
                                                        launchBiometric(strings.bioReady) { unlockAndFinish(app, cfg) }
                                                    }
                                                }
                                            )
                                            Text(strings.bioReady, color = c.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        LiquidGlassKeypad(
                                            enabled = cooldown == 0,
                                            bioEnabled = !isChallenge || bioReady,
                                            keySize = if (cooldown > 0) 64.dp else 72.dp,
                                            onDigit = { digit ->
                                                if (cooldown > 0 || pin.length >= 4) return@LiquidGlassKeypad
                                                app.feedback.tap(digit.toIntOrNull() ?: 0)
                                                pin += digit
                                                if (pin.length == 4) {
                                                    val entered = pin
                                                    val matched = if (isChallenge) {
                                                        ChallengeCrypto.verify(entered, cfg.challengeSaltHex, cfg.challengeHashHex)
                                                    } else {
                                                        app.vault.verifyMasterPin(entered)
                                                    }
                                                    if (matched) {
                                                        if (previewOnly) {
                                                            app.feedback.success()
                                                            finish()
                                                        } else {
                                                            unlockAndFinish(app, cfg)
                                                        }
                                                    } else {
                                                        app.feedback.error()
                                                        isError = true
                                                        if (!previewOnly) app.vault.incrementTodayAttempt()
                                                        if (isChallenge) {
                                                            val nextDone = (cfg.attemptsDone + 1).coerceAtMost(cfg.targetAttempts)
                                                            cfg = cfg.copy(attemptsDone = nextDone)
                                                            if (!previewOnly) app.vault.upsertApp(cfg)
                                                            if (nextDone < cfg.targetAttempts) {
                                                                val delaySec = cfg.curve.delayForAttempt(nextDone)
                                                                cooldownTotal = delaySec
                                                                cooldown = delaySec
                                                            }
                                                        }
                                                        scope.launch {
                                                            shake.snapTo(-18f)
                                                            shake.animateTo(15f, tween(65))
                                                            shake.animateTo(-10f, tween(65))
                                                            shake.animateTo(0f, tween(80))
                                                            delay(130)
                                                            pin = ""
                                                            isError = false
                                                        }
                                                    }
                                                }
                                            },
                                            onDelete = {
                                                app.feedback.tap(-3)
                                                if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            },
                                            onBiometric = {
                                                if (previewOnly) {
                                                    app.feedback.success()
                                                    finish()
                                                } else {
                                                    launchBiometric(strings.gateSub) { unlockAndFinish(app, cfg) }
                                                }
                                            }
                                        )
                                    }
                                }

                                Text("SHA-256 + CSPRNG • 100% Offline", color = c.textMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun launchBiometric(subtitle: String, onSuccess: () -> Unit) {
        val mgr = BiometricManager.from(this)
        val canAuth = mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Jaafarlock")
                .setSubtitle(subtitle)
                .setNegativeButtonText("Cancel")
                .build()
        )
    }

    private fun unlockAndFinish(app: JaafarlockApp, cfg: LockedAppConfig) {
        app.feedback.success()
        val now = System.currentTimeMillis()
        val nextUntil = when (cfg.gracePeriod) {
            GracePeriod.INSTANT -> 0L
            GracePeriod.SCREEN_OFF -> -1L
            else -> now + cfg.gracePeriod.seconds * 1000L
        }
        val freshHash = if (cfg.mode == LockMode.CHALLENGE) ChallengeCrypto.generateUnrecoverableChallenge() else null
        app.vault.upsertApp(
            cfg.copy(
                attemptsDone = 0,
                unlockedUntilMs = nextUntil,
                challengeSaltHex = freshHash?.saltHex ?: cfg.challengeSaltHex,
                challengeHashHex = freshHash?.hashHex ?: cfg.challengeHashHex
            )
        )
        finish()
    }

    private fun goHomeAndFinish(app: JaafarlockApp) {
        app.vault.incrementTodayResisted()
        startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )
        finish()
    }

    companion object {
        const val EXTRA_PKG = "extra_pkg"
        const val EXTRA_PREVIEW_ONLY = "extra_preview_only"
    }
}
