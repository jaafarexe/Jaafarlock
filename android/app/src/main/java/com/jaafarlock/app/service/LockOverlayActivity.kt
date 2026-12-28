package com.jaafarlock.app.service

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.jaafarlock.app.JaafarlockApp
import com.jaafarlock.app.core.crypto.ChallengeCrypto
import com.jaafarlock.app.core.i18n.ArabicStrings
import com.jaafarlock.app.core.i18n.EnglishStrings
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.GracePeriod
import com.jaafarlock.app.core.model.LockMode
import com.jaafarlock.app.ui.components.AttemptOrbsRow
import com.jaafarlock.app.ui.components.AuroraBackdrop
import com.jaafarlock.app.ui.components.DisguiseOverlay
import com.jaafarlock.app.ui.components.LiquidGlassCard
import com.jaafarlock.app.ui.components.LiquidGlassKeypad
import com.jaafarlock.app.ui.components.PinDotsRow
import com.jaafarlock.app.ui.theme.JaafarlockTheme
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LockOverlayActivity : AppCompatActivity() {

    private lateinit var targetPkg: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetPkg = intent.getStringExtra(EXTRA_PKG) ?: run { finish(); return }
        val app = application as JaafarlockApp
        val settings = app.vault.loadSettings()
        val initialConfig = app.vault.findApp(targetPkg) ?: run { finish(); return }
        val strings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

        setContent {
            JaafarlockTheme(settings.themeId, settings.appearanceMode, settings.language) {
                BackHandler { goHomeAndFinish(app) }

                var cfg by remember { mutableStateOf(initialConfig) }
                var pin by remember { mutableStateOf("") }
                var isError by remember { mutableStateOf(false) }
                var cooldown by remember { mutableIntStateOf(0) }
                var showDisguise by remember { mutableStateOf(cfg.mode == LockMode.DISGUISE) }
                val shake = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()

                val isChallenge = cfg.mode == LockMode.CHALLENGE
                val bioReady = isChallenge && cfg.attemptsDone >= cfg.targetAttempts

                LaunchedEffect(cooldown) {
                    if (cooldown > 0) {
                        delay(1000L)
                        cooldown -= 1
                        if (cooldown == 0) app.feedback.tap(5) else app.feedback.tick()
                    }
                }

                LaunchedEffect(bioReady) {
                    if (bioReady) launchBiometric(strings.bioReady) { unlockAndFinish(app, cfg) }
                }

                if (showDisguise) {
                    DisguiseOverlay(
                        strings = strings,
                        onRevealUnlock = {
                            app.feedback.tap(6)
                            showDisguise = false
                            launchBiometric(strings.gateSub) { unlockAndFinish(app, cfg) }
                        },
                        onDismissFake = { goHomeAndFinish(app) }
                    )
                } else {
                    val c = LocalJaafarColors.current
                    Box(modifier = Modifier.fillMaxSize()) {
                        AuroraBackdrop()
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(c.glassBg)
                                        .border(1.dp, c.glassBorder, CircleShape)
                                        .padding(horizontal = 14.dp, vertical = 5.dp)
                                ) {
                                    Text(strings.modeName(cfg.mode), color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(cfg.appName, color = c.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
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
                                    Spacer(Modifier.height(10.dp))
                                    PinDotsRow(length = 4, filled = pin.length, error = isError, shakeOffsetX = shake.value)
                                }
                                if (isChallenge) {
                                    Spacer(Modifier.height(6.dp))
                                    AttemptOrbsRow(
                                        done = cfg.attemptsDone,
                                        total = cfg.targetAttempts,
                                        label = strings.attemptOf(cfg.attemptsDone, cfg.targetAttempts, settings.language)
                                    )
                                }
                            }

                            if (cooldown > 0) {
                                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(strings.cooldownWait, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(strings.cooldownHint, color = c.textSecondary, fontSize = 11.sp)
                                        }
                                        Text("${cooldown}s", color = c.warning, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (bioReady) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(110.dp)
                                            .clip(CircleShape)
                                            .background(c.accent.copy(alpha = 0.16f))
                                            .border(1.5.dp, c.accent.copy(alpha = 0.65f), CircleShape)
                                            .clickable { launchBiometric(strings.bioReady) { unlockAndFinish(app, cfg) } },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Fingerprint, contentDescription = "Fingerprint", tint = c.accent, modifier = Modifier.size(54.dp))
                                    }
                                    Text(strings.bioReady, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                LiquidGlassKeypad(
                                    enabled = cooldown == 0,
                                    bioEnabled = !isChallenge || bioReady,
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
                                                unlockAndFinish(app, cfg)
                                            } else {
                                                app.feedback.error()
                                                isError = true
                                                app.vault.incrementTodayAttempt()
                                                if (isChallenge) {
                                                    val nextDone = (cfg.attemptsDone + 1).coerceAtMost(cfg.targetAttempts)
                                                    cfg = cfg.copy(attemptsDone = nextDone)
                                                    app.vault.upsertApp(cfg)
                                                    if (nextDone < cfg.targetAttempts) {
                                                        cooldown = cfg.curve.delayForAttempt(nextDone)
                                                    }
                                                }
                                                scope.launch {
                                                    shake.snapTo(-18f)
                                                    shake.animateTo(16f, tween(70))
                                                    shake.animateTo(-10f, tween(70))
                                                    shake.animateTo(0f, tween(90))
                                                    delay(140)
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
                                        launchBiometric(strings.gateSub) { unlockAndFinish(app, cfg) }
                                    }
                                )
                            }

                            Text("SHA-256 + CSPRNG • 100% Offline", color = c.textMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    private fun launchBiometric(subtitle: String, onSuccess: () -> Unit) {
        val mgr = BiometricManager.from(this)
        if (mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) {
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
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Jaafarlock")
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancel")
            .build()
        prompt.authenticate(info)
    }

    private fun unlockAndFinish(app: JaafarlockApp, cfg: com.jaafarlock.app.core.model.LockedAppConfig) {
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
    }
}
