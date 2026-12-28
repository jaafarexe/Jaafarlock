package com.jaafarlock.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.jaafarlock.app.core.i18n.ArabicStrings
import com.jaafarlock.app.core.i18n.EnglishStrings
import com.jaafarlock.app.core.i18n.JaafarStrings
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.AppearanceMode
import com.jaafarlock.app.core.model.CooldownCurve
import com.jaafarlock.app.core.model.GracePeriod
import com.jaafarlock.app.core.model.LockMode
import com.jaafarlock.app.core.model.LockedAppConfig
import com.jaafarlock.app.core.model.ThemeId
import com.jaafarlock.app.core.model.VaultSettings
import com.jaafarlock.app.service.AppMonitorService
import com.jaafarlock.app.service.LockAccessibilityService
import com.jaafarlock.app.service.LockOverlayActivity
import com.jaafarlock.app.ui.components.AuroraBackdrop
import com.jaafarlock.app.ui.components.BiometricPulseButton
import com.jaafarlock.app.ui.components.DockItem
import com.jaafarlock.app.ui.components.FloatingGlassDock
import com.jaafarlock.app.ui.components.GlassSegmentedControl
import com.jaafarlock.app.ui.components.GlassSwitch
import com.jaafarlock.app.ui.components.JaafarlockEmblem
import com.jaafarlock.app.ui.components.LiquidGlassCard
import com.jaafarlock.app.ui.components.LiquidGlassKeypad
import com.jaafarlock.app.ui.components.MiniThemePreviewCard
import com.jaafarlock.app.ui.components.PinDotsRow
import com.jaafarlock.app.ui.components.RealAppIcon
import com.jaafarlock.app.ui.theme.JaafarFontFamily
import com.jaafarlock.app.ui.theme.JaafarlockTheme
import com.jaafarlock.app.ui.theme.LocalJaafarColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private var refreshSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        AppMonitorService.startSafely(this)
        val app = application as JaafarlockApp

        setContent {
            val tick = refreshSignal.intValue
            var settings by remember(tick) { mutableStateOf(app.vault.loadSettings()) }
            var apps by remember(tick) { mutableStateOf(app.vault.loadLockedApps()) }
            var guardActive by remember(tick) { mutableStateOf(isAccessibilityEnabled(this@MainActivity)) }
            var unlocked by remember { mutableStateOf(!settings.selfLockEnabled) }
            var activeTab by remember { mutableIntStateOf(0) }
            var editingApp by remember { mutableStateOf<LockedAppConfig?>(null) }
            var showPicker by remember { mutableStateOf(false) }
            var showPinSheet by remember { mutableStateOf(false) }

            val strings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

            LaunchedEffect(settings.appearanceMode) {
                WindowInsetsControllerCompat(window, window.decorView).apply {
                    val light = settings.appearanceMode == AppearanceMode.LIGHT
                    isAppearanceLightStatusBars = light
                    isAppearanceLightNavigationBars = light
                }
            }

            fun updateSettings(next: VaultSettings) {
                settings = next
                app.feedback.soundEnabled = next.soundEnabled
                app.feedback.hapticsEnabled = next.hapticsEnabled
                app.vault.saveSettings(next)
            }

            fun saveApp(cfg: LockedAppConfig) {
                app.vault.upsertApp(cfg)
                apps = app.vault.loadLockedApps()
            }

            fun removeApp(pkg: String) {
                app.vault.removeApp(pkg)
                apps = app.vault.loadLockedApps()
            }

            fun openPreviewLock(cfg: LockedAppConfig) {
                app.vault.upsertApp(cfg)
                startActivity(
                    Intent(this@MainActivity, LockOverlayActivity::class.java).apply {
                        putExtra(LockOverlayActivity.EXTRA_PKG, cfg.packageName)
                        putExtra(LockOverlayActivity.EXTRA_PREVIEW_ONLY, true)
                    }
                )
            }

            JaafarlockTheme(settings.themeId, settings.appearanceMode, settings.language) {
                BackHandler(enabled = showPicker || editingApp != null || showPinSheet || activeTab != 0) {
                    when {
                        showPicker -> showPicker = false
                        editingApp != null -> editingApp = null
                        showPinSheet -> showPinSheet = false
                        activeTab != 0 -> activeTab = 0
                    }
                }
                val c = LocalJaafarColors.current
                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraBackdrop()

                    AnimatedContent(
                        targetState = unlocked,
                        transitionSpec = { (fadeIn(tween(260)) + scaleIn(tween(280), 0.96f)) togetherWith fadeOut(tween(180)) },
                        label = "gateOrMain"
                    ) { isOpen ->
                        if (!isOpen) {
                            SelfLockGate(
                                strings = strings,
                                hasBiometric = hasBiometrics(this@MainActivity),
                                onBiometric = {
                                    authenticateWithBiometric(strings.gateSub) {
                                        app.feedback.success()
                                        unlocked = true
                                    }
                                },
                                onVerifyPin = { pin ->
                                    val ok = app.vault.verifyMasterPin(pin)
                                    if (ok) {
                                        app.feedback.success()
                                        unlocked = true
                                    } else {
                                        app.feedback.error()
                                    }
                                    ok
                                },
                                onTapDigit = { app.feedback.tap(it) }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            ) {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                                    label = "tabContent"
                                ) { tab ->
                                    when (tab) {
                                        0 -> HomeVaultScreen(
                                            settings = settings,
                                            apps = apps,
                                            guardActive = guardActive,
                                            strings = strings,
                                            onToggleMute = {
                                                val next = !settings.soundEnabled
                                                updateSettings(settings.copy(soundEnabled = next))
                                                if (next) app.feedback.toggle(true)
                                            },
                                            onAddApp = { app.feedback.tap(1); showPicker = true },
                                            onEditApp = { app.feedback.tap(2); editingApp = it },
                                            onTestApp = { app.feedback.tap(3); openPreviewLock(it) },
                                            onOpenAccessibility = {
                                                app.feedback.tap(1)
                                                runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                                            }
                                        )
                                        1 -> ThemesStudioScreen(
                                            settings = settings,
                                            strings = strings,
                                            onSelectMode = {
                                                app.feedback.toggle(it != AppearanceMode.LIGHT)
                                                updateSettings(settings.copy(appearanceMode = it))
                                            },
                                            onSelectTheme = {
                                                app.feedback.tap(2)
                                                updateSettings(settings.copy(themeId = it))
                                            }
                                        )
                                        else -> SettingsStudioScreen(
                                            settings = settings,
                                            guardActive = guardActive,
                                            hasCustomPin = app.vault.hasCustomMasterPin(),
                                            strings = strings,
                                            onUpdate = { updateSettings(it) },
                                            onToggleLang = {
                                                app.feedback.toggle(true)
                                                val next = if (settings.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                                                updateSettings(settings.copy(language = next))
                                            },
                                            onOpenPinSheet = { app.feedback.tap(2); showPinSheet = true },
                                            onOpenAccessibility = {
                                                runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                                            },
                                            onTestTap = { app.feedback.tap(4) },
                                            onTestError = { app.feedback.error() },
                                            onTestUnlock = { app.feedback.success() },
                                            onResetStats = {
                                                app.feedback.toggle(false)
                                                app.vault.resetTodayStats()
                                                settings = app.vault.loadSettings()
                                            }
                                        )
                                    }
                                }

                                // Soft scroll edge gradient behind floating dock
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, c.bgBase.copy(alpha = 0.72f), c.bgBase.copy(alpha = 0.94f))
                                            )
                                        )
                                )

                                FloatingGlassDock(
                                    items = listOf(
                                        DockItem(strings.tabHome, Icons.Rounded.Lock),
                                        DockItem(strings.tabThemes, Icons.Rounded.ColorLens),
                                        DockItem(strings.tabSettings, Icons.Rounded.Settings)
                                    ),
                                    selectedIndex = activeTab,
                                    onSelect = {
                                        app.feedback.tap(it)
                                        activeTab = it
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 20.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    // Bespoke Luxury Bottom Sheet: Multi-Select Add Apps
                    GlassModalSheet(visible = showPicker, onDismiss = { showPicker = false }) {
                        AppPickerSheetContent(
                            alreadyLocked = apps.map { it.packageName }.toSet(),
                            strings = strings,
                            onClose = { showPicker = false },
                            onToggleFeedback = { checked -> app.feedback.toggle(checked) },
                            onPickMultiple = { picked ->
                                if (picked.isNotEmpty()) {
                                    app.feedback.success()
                                    app.vault.upsertApps(
                                        picked.map { (pkg, name) ->
                                            LockedAppConfig(packageName = pkg, appName = name, mode = LockMode.CHALLENGE)
                                        }
                                    )
                                    apps = app.vault.loadLockedApps()
                                }
                                showPicker = false
                            }
                        )
                    }

                    // Bespoke Luxury Bottom Sheet: Edit App Lock
                    GlassModalSheet(visible = editingApp != null, onDismiss = { editingApp = null }) {
                        editingApp?.let { target ->
                            AppConfigSheetContent(
                                config = target,
                                language = settings.language,
                                strings = strings,
                                onClose = { editingApp = null },
                                onSave = { updated ->
                                    app.feedback.success()
                                    saveApp(updated)
                                    editingApp = null
                                },
                                onTestLock = { previewCfg ->
                                    editingApp = null
                                    openPreviewLock(previewCfg)
                                },
                                onEmergencyDisable = {
                                    authenticateWithBiometric(strings.emergencyOverride) {
                                        app.feedback.success()
                                        saveApp(target.copy(enabled = false, attemptsDone = 0, unlockedUntilMs = 0L))
                                        editingApp = null
                                    }
                                },
                                onRemove = {
                                    app.feedback.toggle(false)
                                    removeApp(target.packageName)
                                    editingApp = null
                                }
                            )
                        }
                    }

                    // Bespoke Luxury Bottom Sheet: Change Master PIN
                    GlassModalSheet(visible = showPinSheet, onDismiss = { showPinSheet = false }) {
                        MasterPinSheetContent(
                            strings = strings,
                            onClose = { showPinSheet = false },
                            onSavePin = { newPin ->
                                app.vault.setMasterPin(newPin)
                                app.feedback.success()
                                showPinSheet = false
                            },
                            onTapDigit = { app.feedback.tap(it) }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshSignal.intValue += 1
    }

    private fun hasBiometrics(ctx: Context): Boolean = runCatching {
        BiometricManager.from(ctx).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }.getOrDefault(false)

    private fun isAccessibilityEnabled(ctx: Context): Boolean = runCatching {
        val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        enabled.contains(ctx.packageName) && enabled.contains(LockAccessibilityService::class.java.simpleName)
    }.getOrDefault(false)

    private fun authenticateWithBiometric(subtitle: String, onSuccess: () -> Unit) {
        if (!hasBiometrics(this)) {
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
        runCatching {
            prompt.authenticate(
                BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Jaafarlock")
                    .setSubtitle(subtitle)
                    .setNegativeButtonText("PIN")
                    .build()
            )
        }
    }
}

/* ============================================================
   SELF-LOCK GATE (Biometric + PIN Fallback)
   ============================================================ */
@Composable
private fun SelfLockGate(
    strings: JaafarStrings,
    hasBiometric: Boolean,
    onBiometric: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onTapDigit: (Int) -> Unit
) {
    val c = LocalJaafarColors.current
    var usePin by remember { mutableStateOf(!hasBiometric) }
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(hasBiometric) {
        if (hasBiometric) {
            delay(260)
            onBiometric()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
            JaafarlockEmblem(size = 84.dp, cornerRadius = 24.dp, showGlow = true)
            Spacer(Modifier.height(18.dp))
            Text(strings.gateTitle, color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(strings.gateSub, color = c.textSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        }

        if (usePin) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
                PinDotsRow(4, pin.length, isError, shake.value)
                LiquidGlassKeypad(
                    enabled = true,
                    bioEnabled = hasBiometric,
                    onDigit = { d ->
                        if (pin.length >= 4) return@LiquidGlassKeypad
                        onTapDigit(d.toIntOrNull() ?: 0)
                        pin += d
                        if (pin.length == 4) {
                            val ok = onVerifyPin(pin)
                            if (!ok) {
                                isError = true
                                scope.launch {
                                    shake.snapTo(-18f)
                                    shake.animateTo(15f, tween(65))
                                    shake.animateTo(-10f, tween(65))
                                    shake.animateTo(0f, tween(80))
                                    delay(140)
                                    pin = ""
                                    isError = false
                                }
                            }
                        }
                    },
                    onDelete = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
                    onBiometric = { if (hasBiometric) onBiometric() }
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BiometricPulseButton(onClick = onBiometric, size = 108.dp)
                Text(strings.bioTapPrompt, color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.glassSubtle)
                        .border(0.85.dp, c.glassBorderTop, CircleShape)
                        .clickable { usePin = true }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(strings.usePinFallback, color = c.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(c.success.copy(alpha = 0.12f))
                .border(0.8.dp, c.success.copy(alpha = 0.30f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(strings.offlineBadge, color = c.success, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ============================================================
   TAB 1: VAULT / HOME
   ============================================================ */
@Composable
private fun HomeVaultScreen(
    settings: VaultSettings,
    apps: List<LockedAppConfig>,
    guardActive: Boolean,
    strings: JaafarStrings,
    onToggleMute: () -> Unit,
    onAddApp: () -> Unit,
    onEditApp: (LockedAppConfig) -> Unit,
    onTestApp: (LockedAppConfig) -> Unit,
    onOpenAccessibility: () -> Unit
) {
    val c = LocalJaafarColors.current
    var filterMode by remember { mutableStateOf<LockMode?>(null) }
    val filteredApps = remember(apps, filterMode) {
        if (filterMode == null) apps else apps.filter { it.mode == filterMode }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        // Luxury Header with emblem + live status pill + glass actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JaafarlockEmblem(size = 46.dp, cornerRadius = 14.dp, showGlow = true)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Jaafarlock", color = c.textPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background((if (guardActive) c.success else c.warning).copy(alpha = 0.16f))
                                .border(0.7.dp, (if (guardActive) c.success else c.warning).copy(alpha = 0.42f), CircleShape)
                                .clickable { if (!guardActive) onOpenAccessibility() }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (guardActive) strings.statusActive else strings.statusSetup,
                                color = if (guardActive) c.success else c.warning,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(strings.homeSub, color = c.textSecondary, fontSize = 12.sp)
                }
                CircleGlassButton(
                    icon = if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    tint = if (settings.soundEnabled) c.textPrimary else c.textMuted,
                    onClick = onToggleMute
                )
                CircleGlassButton(
                    icon = Icons.Rounded.Add,
                    tint = c.accent,
                    accentBorder = true,
                    onClick = onAddApp
                )
            }
        }

        // Hero Analytics Card
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp, elevation = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                        val sweep = (settings.todayAttempts / 12f).coerceIn(0.06f, 1f) * 360f
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(c.glassSubtle, 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(
                                brush = Brush.sweepGradient(listOf(c.accent, c.accent2, c.accent)),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                style = Stroke(8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${settings.todayAttempts}", color = c.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.dailyTitle, color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(strings.dailyCaption, color = c.textSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniStatPill("${settings.todayResisted} ${strings.resistedLabel}", c.success)
                            MiniStatPill("${apps.count { it.enabled }} ${strings.protectedLabel}", c.accent)
                        }
                    }
                }
            }
        }

        // Actionable Permissions Banner (only emphasized when not yet enabled)
        if (!guardActive) {
            item {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenAccessibility() },
                    cornerRadius = 22.dp,
                    accentGlow = true
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.warning.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = c.warning, modifier = Modifier.size(21.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.permissionsNeeded, color = c.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            Text(strings.permissionsDesc, color = c.textSecondary, fontSize = 11.5.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }

        // Horizontal Filter Pills
        if (apps.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChipPill(strings.filterAll, filterMode == null) { filterMode = null }
                    }
                    items(LockMode.entries) { m ->
                        FilterChipPill(strings.modeName(m), filterMode == m) { filterMode = if (filterMode == m) null else m }
                    }
                }
            }
        }

        // Section Label
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.protectedApps, color = c.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(strings.activeCount(apps.count { it.enabled }), color = c.textMuted, fontSize = 11.5.sp)
            }
        }

        // Empty State or Protected App Cards
        if (filteredApps.isEmpty()) {
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        JaafarlockEmblem(size = 64.dp, cornerRadius = 18.dp, showGlow = true)
                        Spacer(Modifier.height(4.dp))
                        Text(strings.emptyTitle, color = c.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(strings.emptyDesc, color = c.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .shadow(12.dp, CircleShape, ambientColor = c.accent.copy(alpha = 0.45f), spotColor = c.accent.copy(alpha = 0.45f))
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(c.accent, c.accent2)))
                                .clickable { onAddApp() }
                                .padding(horizontal = 26.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = c.accentInk, modifier = Modifier.size(18.dp))
                                Text(strings.emptyCta, color = c.accentInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredApps, key = { it.packageName }) { appCfg ->
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { onEditApp(appCfg) },
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RealAppIcon(appCfg.packageName, appCfg.appName, size = 48.dp, cornerRadius = 14.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(appCfg.appName, color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val badgeColor = if (!appCfg.enabled) c.textMuted else when (appCfg.mode) {
                                    LockMode.CHALLENGE -> c.accent
                                    LockMode.DISGUISE -> c.warning
                                    LockMode.SCHEDULED -> c.accent2
                                    LockMode.STANDARD -> c.success
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(badgeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (!appCfg.enabled) strings.pausedLabel
                                        else if (appCfg.mode == LockMode.CHALLENGE) "${strings.modeName(appCfg.mode)} • ${appCfg.attemptsDone}/${appCfg.targetAttempts}"
                                        else strings.modeName(appCfg.mode),
                                        color = badgeColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        // Quick Test Lock button
                        CircleGlassButton(icon = Icons.Rounded.PlayArrow, tint = c.accent, size = 36.dp) { onTestApp(appCfg) }
                        CircleGlassButton(icon = Icons.Rounded.Tune, tint = c.textSecondary, size = 36.dp) { onEditApp(appCfg) }
                    }
                }
            }
        }
    }
}

/* ============================================================
   TAB 2: THEMES STUDIO
   ============================================================ */
@Composable
private fun ThemesStudioScreen(
    settings: VaultSettings,
    strings: JaafarStrings,
    onSelectMode: (AppearanceMode) -> Unit,
    onSelectTheme: (ThemeId) -> Unit
) {
    val c = LocalJaafarColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(strings.themesTitle, color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                Text(strings.themesSub, color = c.textSecondary, fontSize = 13.sp)
            }
        }
        item {
            val modes = listOf(AppearanceMode.LIGHT, AppearanceMode.DARK, AppearanceMode.OLED)
            GlassSegmentedControl(
                options = listOf(strings.modeLight, strings.modeDark, strings.modeOled),
                selectedIndex = modes.indexOf(settings.appearanceMode).coerceAtLeast(0),
                onSelect = { onSelectMode(modes[it]) }
            )
        }
        items(ThemeId.entries.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { tid ->
                    MiniThemePreviewCard(
                        themeId = tid,
                        appearanceMode = settings.appearanceMode,
                        arabic = settings.language == AppLanguage.AR,
                        selected = settings.themeId == tid,
                        onClick = { onSelectTheme(tid) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/* ============================================================
   TAB 3: SETTINGS & SOUND STUDIO
   ============================================================ */
@Composable
private fun SettingsStudioScreen(
    settings: VaultSettings,
    guardActive: Boolean,
    hasCustomPin: Boolean,
    strings: JaafarStrings,
    onUpdate: (VaultSettings) -> Unit,
    onToggleLang: () -> Unit,
    onOpenPinSheet: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onTestTap: () -> Unit,
    onTestError: () -> Unit,
    onTestUnlock: () -> Unit,
    onResetStats: () -> Unit
) {
    val c = LocalJaafarColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(strings.settingsTitle, color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                Text(strings.settingsSub, color = c.textSecondary, fontSize = 13.sp)
            }
        }

        // Section: Audio & Haptics
        item {
            SectionLabel(strings.sectionExperience)
            Spacer(Modifier.height(6.dp))
            LiquidGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsSwitchRow(Icons.Rounded.VolumeUp, Color(0xFF3B82F6), strings.soundTitle, strings.soundDesc, settings.soundEnabled) {
                        onUpdate(settings.copy(soundEnabled = it))
                    }
                    RowDivider()
                    SettingsSwitchRow(Icons.Rounded.Vibration, Color(0xFF8B5CF6), strings.hapticTitle, strings.hapticDesc, settings.hapticsEnabled) {
                        onUpdate(settings.copy(hapticsEnabled = it))
                    }
                    RowDivider()
                    // Sound Tester Strip
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SoundTestPill(strings.soundTestTap, Icons.Rounded.GraphicEq, Modifier.weight(1f), onTestTap)
                        SoundTestPill(strings.soundTestError, Icons.Rounded.WarningAmber, Modifier.weight(1f), onTestError)
                        SoundTestPill(strings.soundTestUnlock, Icons.Rounded.CheckCircle, Modifier.weight(1f), onTestUnlock)
                    }
                }
            }
        }

        // Section: Security & Privacy
        item {
            SectionLabel(strings.sectionSecurity)
            Spacer(Modifier.height(6.dp))
            LiquidGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsSwitchRow(Icons.Rounded.Fingerprint, Color(0xFF10B981), strings.selfLockTitle, strings.selfLockDesc, settings.selfLockEnabled) {
                        onUpdate(settings.copy(selfLockEnabled = it))
                    }
                    RowDivider()
                    SettingsClickRow(
                        icon = Icons.Rounded.Key,
                        iconBg = Color(0xFFF59E0B),
                        title = strings.masterPinTitle,
                        subtitle = if (hasCustomPin) strings.masterPinCustom else strings.masterPinDefault,
                        onClick = onOpenPinSheet
                    )
                    RowDivider()
                    SettingsClickRow(
                        icon = Icons.Rounded.Security,
                        iconBg = if (guardActive) Color(0xFF10B981) else Color(0xFFEF4444),
                        title = if (guardActive) strings.permissionsReady else strings.permissionsNeeded,
                        subtitle = strings.permissionsDesc,
                        onClick = onOpenAccessibility
                    )
                }
            }
        }

        // Section: System
        item {
            SectionLabel(strings.sectionSystem)
            Spacer(Modifier.height(6.dp))
            LiquidGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsClickRow(
                        icon = Icons.Rounded.Language,
                        iconBg = Color(0xFF0EA5E9),
                        title = strings.langTitle,
                        subtitle = if (settings.language == AppLanguage.AR) "العربية (RTL)" else "English (LTR)",
                        trailing = "AR/EN",
                        onClick = onToggleLang
                    )
                    RowDivider()
                    SettingsClickRow(
                        icon = Icons.Rounded.Refresh,
                        iconBg = Color(0xFF64748B),
                        title = strings.resetStatsTitle,
                        subtitle = strings.resetStatsDesc,
                        onClick = onResetStats
                    )
                }
            }
        }

        // Offline Guarantee Card
        item {
            LiquidGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = c.success, modifier = Modifier.size(22.dp))
                    Column {
                        Text(strings.offlineBadge, color = c.success, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(strings.offlineDesc, color = c.textSecondary, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

/* ============================================================
   BESPOKE LUXURY GLASS BOTTOM SHEET FRAMEWORK
   ============================================================ */
@Composable
private fun GlassModalSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = LocalJaafarColors.current
    if (visible) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (c.isDark) 0.62f else 0.36f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .navigationBarsPadding(),
                cornerRadius = 32.dp,
                strong = true,
                elevation = 28.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(c.textMuted.copy(alpha = 0.45f))
                    )
                    Spacer(Modifier.height(14.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun AppPickerSheetContent(
    alreadyLocked: Set<String>,
    strings: JaafarStrings,
    onClose: () -> Unit,
    onToggleFeedback: (Boolean) -> Unit,
    onPickMultiple: (List<Pair<String, String>>) -> Unit
) {
    val ctx = LocalContext.current
    val c = LocalJaafarColors.current
    var query by remember { mutableStateOf("") }
    var selectedPkgs by remember { mutableStateOf(emptySet<String>()) }
    val allApps = remember {
        runCatching {
            val pm = ctx.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
                .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
                .distinctBy { it.first }
                .filter { (pkg, _) -> pkg != ctx.packageName && pkg !in alreadyLocked }
                .sortedBy { it.second.lowercase() }
        }.getOrDefault(emptyList())
    }
    val filtered = remember(query, allApps) {
        if (query.isBlank()) allApps else allApps.filter { it.second.contains(query, ignoreCase = true) }
    }
    val allFilteredSelected = filtered.isNotEmpty() && filtered.all { it.first in selectedPkgs }

    Column(modifier = Modifier.fillMaxWidth().height(540.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(strings.addApps, color = c.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                if (selectedPkgs.isNotEmpty()) {
                    Text(
                        "${selectedPkgs.size} / ${allApps.size}",
                        color = c.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (filtered.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (allFilteredSelected) c.accent.copy(alpha = 0.22f) else c.glassSubtle)
                            .border(0.8.dp, if (allFilteredSelected) c.accent else c.glassBorderTop.copy(alpha = 0.35f), CircleShape)
                            .clickable {
                                val nextSelect = !allFilteredSelected
                                onToggleFeedback(nextSelect)
                                selectedPkgs = if (nextSelect) {
                                    selectedPkgs + filtered.map { it.first }
                                } else {
                                    selectedPkgs - filtered.map { it.first }.toSet()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            if (allFilteredSelected) strings.clearSelection else strings.selectAll,
                            color = if (allFilteredSelected) c.accent else c.textSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                CircleGlassButton(Icons.Rounded.Close, c.textPrimary, size = 34.dp, onClick = onClose)
            }
        }
        // Glass search field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(c.glassSubtle)
                .border(0.8.dp, c.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(18.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = c.textPrimary, fontFamily = JaafarFontFamily, fontSize = 14.5.sp),
                cursorBrush = SolidColor(c.accent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (query.isEmpty()) Text(strings.searchApps, color = c.textMuted, fontSize = 14.sp)
                    inner()
                }
            )
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.first }) { (pkg, label) ->
                val isSelected = pkg in selectedPkgs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) c.accent.copy(alpha = if (c.isDark) 0.20f else 0.12f) else c.glassSubtle
                        )
                        .border(
                            width = if (isSelected) 1.2.dp else 0.6.dp,
                            color = if (isSelected) c.accent else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            val next = !isSelected
                            onToggleFeedback(next)
                            selectedPkgs = if (next) selectedPkgs + pkg else selectedPkgs - pkg
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RealAppIcon(pkg, label, size = 40.dp, cornerRadius = 11.dp)
                    Text(
                        label,
                        color = c.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // Crisp multi-select indicator
                    if (isSelected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = c.accent, modifier = Modifier.size(23.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, c.textMuted.copy(alpha = 0.45f), CircleShape)
                        )
                    }
                }
            }
        }
        // Sticky batch lock action button
        val canSubmit = selectedPkgs.isNotEmpty()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (canSubmit) Brush.horizontalGradient(listOf(c.accent, c.accent2))
                    else Brush.horizontalGradient(listOf(c.glassSubtle, c.glassSubtle))
                )
                .border(
                    width = if (canSubmit) 0.dp else 0.8.dp,
                    color = if (canSubmit) Color.Transparent else c.glassBorderTop.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(enabled = canSubmit) {
                    val chosen = allApps.filter { it.first in selectedPkgs }
                    onPickMultiple(chosen)
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canSubmit) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = c.accentInk, modifier = Modifier.size(18.dp))
                }
                Text(
                    strings.lockSelectedCount(selectedPkgs.size),
                    color = if (canSubmit) c.accentInk else c.textMuted,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AppConfigSheetContent(
    config: LockedAppConfig,
    language: AppLanguage,
    strings: JaafarStrings,
    onClose: () -> Unit,
    onSave: (LockedAppConfig) -> Unit,
    onTestLock: (LockedAppConfig) -> Unit,
    onEmergencyDisable: () -> Unit,
    onRemove: () -> Unit
) {
    val c = LocalJaafarColors.current
    var mode by remember { mutableStateOf(config.mode) }
    var target by remember { mutableIntStateOf(config.targetAttempts) }
    var curve by remember { mutableStateOf(config.curve) }
    var grace by remember { mutableStateOf(config.gracePeriod) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RealAppIcon(config.packageName, config.appName, size = 48.dp, cornerRadius = 14.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(config.appName, color = c.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(strings.modeName(mode), color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            CircleGlassButton(Icons.Rounded.Close, c.textPrimary, size = 34.dp, onClick = onClose)
        }

        // 2x2 Luxury Lock Mode Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ModeSelectTile(LockMode.CHALLENGE, Icons.Rounded.HourglassTop, mode == LockMode.CHALLENGE, strings, Modifier.weight(1f)) { mode = LockMode.CHALLENGE }
                ModeSelectTile(LockMode.STANDARD, Icons.Rounded.Key, mode == LockMode.STANDARD, strings, Modifier.weight(1f)) { mode = LockMode.STANDARD }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ModeSelectTile(LockMode.SCHEDULED, Icons.Rounded.Schedule, mode == LockMode.SCHEDULED, strings, Modifier.weight(1f)) { mode = LockMode.SCHEDULED }
                ModeSelectTile(LockMode.DISGUISE, Icons.Rounded.VisibilityOff, mode == LockMode.DISGUISE, strings, Modifier.weight(1f)) { mode = LockMode.DISGUISE }
            }
        }

        if (mode == LockMode.CHALLENGE) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.glassSubtle).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.attemptsTarget, color = c.textSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("$target", color = c.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = target.toFloat(),
                    onValueChange = { target = it.toInt() },
                    valueRange = 3f..20f,
                    steps = 16,
                    colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent, inactiveTrackColor = c.glassBorderTop.copy(alpha = 0.25f))
                )
                Text(strings.cooldownCurve, color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    CooldownCurve.entries.forEach { cv ->
                        val active = curve == cv
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) c.accent.copy(alpha = 0.24f) else c.glassFillBottom)
                                .border(0.9.dp, if (active) c.accent else c.glassBorderTop.copy(alpha = 0.28f), CircleShape)
                                .clickable { curve = cv }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when (cv) {
                                    CooldownCurve.GENTLE -> if (language == AppLanguage.AR) "خفيف" else "Gentle"
                                    CooldownCurve.BALANCED -> if (language == AppLanguage.AR) "متوازن" else "Balanced"
                                    CooldownCurve.STRICT -> if (language == AppLanguage.AR) "صارم" else "Strict"
                                },
                                color = if (active) c.textPrimary else c.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                val previewSeq = (1 until target.coerceAtMost(6)).joinToString(" → ") { "${curve.delayForAttempt(it)}s" }
                Text("${strings.sequencePreview} $previewSeq", color = c.warning, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(strings.graceLabel, color = c.textSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(GracePeriod.INSTANT, GracePeriod.FIVE_MIN, GracePeriod.SCREEN_OFF).forEach { g ->
                    val active = grace == g
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) c.accent.copy(alpha = 0.24f) else c.glassSubtle)
                            .border(0.85.dp, if (active) c.accent else c.glassBorderTop.copy(alpha = 0.25f), CircleShape)
                            .clickable { grace = g }
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (language == AppLanguage.AR) g.arLabel else g.enLabel,
                            color = if (active) c.textPrimary else c.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Primary Save + Test Row
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            val updatedCfg = config.copy(enabled = true, mode = mode, targetAttempts = target, curve = curve, gracePeriod = grace, attemptsDone = 0)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(c.accent, c.accent2)))
                    .clickable { onSave(updatedCfg) },
                contentAlignment = Alignment.Center
            ) {
                Text(strings.save, color = c.accentInk, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.glassSubtle)
                    .border(0.85.dp, c.glassBorderTop, RoundedCornerShape(16.dp))
                    .clickable { onTestLock(updatedCfg) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
                    Text(strings.testLockNow, color = c.textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Emergency Override & Remove
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.warning.copy(alpha = 0.14f))
                    .border(0.8.dp, c.warning.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable { onEmergencyDisable() },
                contentAlignment = Alignment.Center
            ) {
                Text(strings.emergencyOverride, color = c.warning, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.danger.copy(alpha = 0.14f))
                    .border(0.8.dp, c.danger.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = c.danger, modifier = Modifier.size(16.dp))
                    Text(strings.remove, color = c.danger, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MasterPinSheetContent(
    strings: JaafarStrings,
    onClose: () -> Unit,
    onSavePin: (String) -> Unit,
    onTapDigit: (Int) -> Unit
) {
    val c = LocalJaafarColors.current
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.masterPinTitle, color = c.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            CircleGlassButton(Icons.Rounded.Close, c.textPrimary, size = 34.dp, onClick = onClose)
        }
        Text(strings.enterNewPin, color = c.textSecondary, fontSize = 13.sp)
        PinDotsRow(4, pin.length, false, 0f)
        LiquidGlassKeypad(
            enabled = true,
            bioEnabled = false,
            keySize = 66.dp,
            onDigit = { d ->
                if (pin.length < 4) {
                    onTapDigit(d.toIntOrNull() ?: 0)
                    pin += d
                    if (pin.length == 4) onSavePin(pin)
                }
            },
            onDelete = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
            onBiometric = {}
        )
    }
}

/* ============================================================
   MICRO UI HELPERS
   ============================================================ */
@Composable
private fun CircleGlassButton(
    icon: ImageVector,
    tint: Color,
    size: androidx.compose.ui.unit.Dp = 40.dp,
    accentBorder: Boolean = false,
    onClick: () -> Unit
) {
    val c = LocalJaafarColors.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(c.glassFillTop, c.glassFillBottom)))
            .border(
                if (accentBorder) 1.dp else 0.8.dp,
                if (accentBorder) c.accent.copy(alpha = 0.55f) else c.glassBorderTop.copy(alpha = 0.65f),
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.48f))
    }
}

@Composable
private fun MiniStatPill(label: String, tint: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .border(0.7.dp, tint.copy(alpha = 0.30f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalJaafarColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) c.accent.copy(alpha = if (c.isDark) 0.28f else 0.16f) else c.glassFillBottom)
            .border(0.85.dp, if (selected) c.accent else c.glassBorderTop.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(label, color = if (selected) c.textPrimary else c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ModeSelectTile(
    mode: LockMode,
    icon: ImageVector,
    selected: Boolean,
    strings: JaafarStrings,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalJaafarColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) c.accent.copy(alpha = if (c.isDark) 0.22f else 0.13f) else c.glassSubtle)
            .border(if (selected) 1.25.dp else 0.75.dp, if (selected) c.accent else c.glassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) c.accent else c.textSecondary, modifier = Modifier.size(20.dp))
        Text(strings.modeName(mode), color = c.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(strings.modeDesc(mode), color = c.textSecondary, fontSize = 10.5.sp, lineHeight = 14.sp, maxLines = 2)
    }
}

@Composable
private fun SectionLabel(text: String) {
    val c = LocalJaafarColors.current
    Text(text, color = c.textSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
}

@Composable
private fun RowDivider() {
    val c = LocalJaafarColors.current
    Box(modifier = Modifier.fillMaxWidth().height(0.6.dp).background(c.glassBorderTop.copy(alpha = 0.25f)))
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val c = LocalJaafarColors.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconBg.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconBg, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = c.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = c.textSecondary, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
        GlassSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingsClickRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    trailing: String = "›",
    onClick: () -> Unit
) {
    val c = LocalJaafarColors.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(iconBg.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconBg, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = c.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = c.textSecondary, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
        Text(trailing, color = c.textMuted, fontSize = if (trailing.length > 1) 11.sp else 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SoundTestPill(label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalJaafarColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.glassSubtle)
            .border(0.8.dp, c.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = c.accent, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
