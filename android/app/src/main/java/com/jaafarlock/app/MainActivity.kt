package com.jaafarlock.app

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.jaafarlock.app.ui.components.AuroraBackdrop
import com.jaafarlock.app.ui.components.GlassSwitch
import com.jaafarlock.app.ui.components.LiquidGlassCard
import com.jaafarlock.app.ui.theme.JaafarlockTheme
import com.jaafarlock.app.ui.theme.LocalJaafarColors

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ContextCompat.startForegroundService(this, Intent(this, AppMonitorService::class.java))
        val app = application as JaafarlockApp

        setContent {
            var settings by remember { mutableStateOf(app.vault.loadSettings()) }
            var apps by remember { mutableStateOf(app.vault.loadLockedApps()) }
            var unlocked by remember { mutableStateOf(!settings.selfLockEnabled) }
            var activeTab by remember { mutableIntStateOf(0) }
            var editingApp by remember { mutableStateOf<LockedAppConfig?>(null) }
            var showPicker by remember { mutableStateOf(false) }

            val strings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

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

            JaafarlockTheme(settings.themeId, settings.appearanceMode, settings.language) {
                val c = LocalJaafarColors.current
                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraBackdrop()

                    if (!unlocked) {
                        SelfLockGate(
                            strings = strings,
                            onAuthenticate = {
                                authenticateWithBiometric(strings.gateSub) {
                                    app.feedback.success()
                                    unlocked = true
                                }
                            },
                            onSkipNoBiometric = {
                                val mgr = BiometricManager.from(this@MainActivity)
                                if (mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) {
                                    unlocked = true
                                }
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            when (activeTab) {
                                0 -> HomeTab(
                                    settings = settings,
                                    apps = apps,
                                    strings = strings,
                                    onToggleMute = {
                                        val next = !settings.soundEnabled
                                        updateSettings(settings.copy(soundEnabled = next))
                                        if (next) app.feedback.toggle(true)
                                    },
                                    onAddApp = {
                                        app.feedback.tap(1)
                                        showPicker = true
                                    },
                                    onEditApp = {
                                        app.feedback.tap(2)
                                        editingApp = it
                                    },
                                    onOpenPermissions = {
                                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                    }
                                )
                                1 -> ThemesTab(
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
                                2 -> SettingsTab(
                                    settings = settings,
                                    strings = strings,
                                    onUpdate = { updateSettings(it) },
                                    onToggleLang = {
                                        app.feedback.toggle(true)
                                        val next = if (settings.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
                                        updateSettings(settings.copy(language = next))
                                    },
                                    onTestFeel = { app.feedback.success() }
                                )
                            }

                            // Floating Liquid Glass Tab Bar
                            LiquidGlassCard(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                                    .fillMaxWidth()
                                    .height(64.dp),
                                cornerRadius = 32.dp,
                                strong = true
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TabPill(
                                        modifier = Modifier.weight(1f),
                                        selected = activeTab == 0,
                                        label = strings.tabHome,
                                        icon = Icons.Rounded.Lock
                                    ) { app.feedback.tap(0); activeTab = 0 }
                                    TabPill(
                                        modifier = Modifier.weight(1f),
                                        selected = activeTab == 1,
                                        label = strings.tabThemes,
                                        icon = Icons.Rounded.ColorLens
                                    ) { app.feedback.tap(1); activeTab = 1 }
                                    TabPill(
                                        modifier = Modifier.weight(1f),
                                        selected = activeTab == 2,
                                        label = strings.tabSettings,
                                        icon = Icons.Rounded.Settings
                                    ) { app.feedback.tap(2); activeTab = 2 }
                                }
                            }
                        }

                        if (showPicker) {
                            InstalledAppsDialog(
                                alreadyLocked = apps.map { it.packageName }.toSet(),
                                strings = strings,
                                onDismiss = { showPicker = false },
                                onPick = { pkg, name ->
                                    app.feedback.success()
                                    saveApp(LockedAppConfig(packageName = pkg, appName = name, mode = LockMode.CHALLENGE))
                                    showPicker = false
                                }
                            )
                        }

                        editingApp?.let { target ->
                            AppConfigDialog(
                                config = target,
                                language = settings.language,
                                strings = strings,
                                onDismiss = { editingApp = null },
                                onSave = { updated ->
                                    app.feedback.success()
                                    saveApp(updated)
                                    editingApp = null
                                },
                                onEmergencyDisable = {
                                    authenticateWithBiometric(strings.emergencyOverride) {
                                        app.feedback.success()
                                        saveApp(target.copy(enabled = false, attemptsDone = 0, unlockedUntilMs = 0L))
                                        editingApp = null
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun authenticateWithBiometric(subtitle: String, onSuccess: () -> Unit) {
        val mgr = BiometricManager.from(this)
        if (mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) {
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
}

@Composable
private fun SelfLockGate(strings: JaafarStrings, onAuthenticate: () -> Unit, onSkipNoBiometric: () -> Unit) {
    val c = LocalJaafarColors.current
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(c.accent.copy(alpha = 0.16f))
                .border(1.5.dp, c.accent.copy(alpha = 0.55f), CircleShape)
                .clickable { onAuthenticate() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = c.accent, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(strings.gateTitle, color = c.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(strings.gateSub, color = c.textSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(c.accent)
                .clickable { onAuthenticate() }
                .padding(horizontal = 28.dp, vertical = 12.dp)
        ) {
            Text(strings.gateTitle, color = c.accentInk, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onSkipNoBiometric) {
            Text(strings.offlineBadge, color = c.textMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HomeTab(
    settings: VaultSettings,
    apps: List<LockedAppConfig>,
    strings: JaafarStrings,
    onToggleMute: () -> Unit,
    onAddApp: () -> Unit,
    onEditApp: (LockedAppConfig) -> Unit,
    onOpenPermissions: () -> Unit
) {
    val c = LocalJaafarColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Jaafarlock", color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                    Text(strings.homeSub, color = c.textSecondary, fontSize = 12.5.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassCard(cornerRadius = 50.dp, modifier = Modifier.size(40.dp).clickable { onToggleMute() }) {
                        Icon(
                            imageVector = if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Sound",
                            tint = c.textPrimary,
                            modifier = Modifier.size(19.dp).align(Alignment.Center)
                        )
                    }
                    LiquidGlassCard(cornerRadius = 50.dp, modifier = Modifier.size(40.dp).clickable { onAddApp() }) {
                        Icon(Icons.Rounded.Add, contentDescription = strings.addApps, tint = c.accent, modifier = Modifier.size(22.dp).align(Alignment.Center))
                    }
                }
            }
        }

        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                        val sweep = (settings.todayAttempts / 12f).coerceIn(0f, 1f) * 360f
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(c.glassBorder, 0f, 360f, false, style = Stroke(6.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(c.accent, -90f, sweep, false, style = Stroke(6.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Text("${settings.todayAttempts}", color = c.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(strings.dailyTitle, color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(strings.dailyCaption, color = c.textSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("${settings.todayResisted} ${strings.resistedLabel}")
                            Chip("${apps.count { it.enabled }} ${strings.protectedLabel}")
                        }
                    }
                }
            }
        }

        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth().clickable { onOpenPermissions() }) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = c.success, modifier = Modifier.size(20.dp))
                    Text(strings.permissionsNeeded, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("›", color = c.textMuted, fontSize = 18.sp)
                }
            }
        }

        item {
            Text(strings.protectedApps, color = c.textSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp, start = 4.dp))
        }

        items(apps, key = { it.packageName }) { appCfg ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth().clickable { onEditApp(appCfg) }) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(c.accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(appCfg.appName.take(2).uppercase(), color = c.accent, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(appCfg.appName, color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val detail = if (appCfg.mode == LockMode.CHALLENGE) {
                            "${strings.modeName(appCfg.mode)} • ${appCfg.attemptsDone}/${appCfg.targetAttempts}"
                        } else {
                            strings.modeName(appCfg.mode)
                        }
                        Text(if (appCfg.enabled) detail else "—", color = c.textSecondary, fontSize = 12.sp)
                    }
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = if (appCfg.enabled) c.accent else c.textMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ThemesTab(
    settings: VaultSettings,
    strings: JaafarStrings,
    onSelectMode: (AppearanceMode) -> Unit,
    onSelectTheme: (ThemeId) -> Unit
) {
    val c = LocalJaafarColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(strings.themesTitle, color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(strings.themesSub, color = c.textSecondary, fontSize = 12.5.sp)
            }
        }
        item {
            LiquidGlassCard(cornerRadius = 50.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        AppearanceMode.LIGHT to strings.modeLight,
                        AppearanceMode.DARK to strings.modeDark,
                        AppearanceMode.OLED to strings.modeOled
                    ).forEach { (m, label) ->
                        val selected = settings.appearanceMode == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (selected) c.glassBgStrong else Color.Transparent)
                                .clickable { onSelectMode(m) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (selected) c.textPrimary else c.textSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        items(ThemeId.entries.chunked(2)) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                pair.forEach { tid ->
                    val previewPalette = com.jaafarlock.app.ui.theme.buildPalette(tid, settings.appearanceMode)
                    val selected = settings.themeId == tid
                    LiquidGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                if (selected) 1.5.dp else 0.dp,
                                if (selected) c.accent else Color.Transparent,
                                RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectTheme(tid) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(previewPalette.accent, previewPalette.accent2)))
                            )
                            Text(tid.displayName, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (settings.language == AppLanguage.AR) tid.arDesc else tid.enDesc,
                                color = c.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    settings: VaultSettings,
    strings: JaafarStrings,
    onUpdate: (VaultSettings) -> Unit,
    onToggleLang: () -> Unit,
    onTestFeel: () -> Unit
) {
    val c = LocalJaafarColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(strings.settingsTitle, color = c.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(strings.settingsSub, color = c.textSecondary, fontSize = 12.5.sp)
            }
        }
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SettingsToggleRow(strings.soundTitle, strings.soundDesc, settings.soundEnabled) {
                        onUpdate(settings.copy(soundEnabled = it))
                    }
                    SettingsToggleRow(strings.hapticTitle, strings.hapticDesc, settings.hapticsEnabled) {
                        onUpdate(settings.copy(hapticsEnabled = it))
                    }
                    SettingsToggleRow(strings.selfLockTitle, strings.selfLockDesc, settings.selfLockEnabled) {
                        onUpdate(settings.copy(selfLockEnabled = it))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onToggleLang() }.padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.langTitle, color = c.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (settings.language == AppLanguage.AR) "العربية (RTL)" else "English (LTR)", color = c.textSecondary, fontSize = 12.sp)
                        }
                        Chip("AR / EN")
                    }
                }
            }
        }
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth().clickable { onTestFeel() }) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.offlineBadge, color = c.success, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = c.success)
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalJaafarColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = c.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = c.textSecondary, fontSize = 12.sp)
        }
        GlassSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun TabPill(
    modifier: Modifier,
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val c = LocalJaafarColors.current
    val bg by animateColorAsState(if (selected) c.accent.copy(alpha = 0.22f) else Color.Transparent, tween(200), label = "tabBg")
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(bg)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) c.textPrimary else c.textSecondary, modifier = Modifier.size(20.dp))
        Text(label, color = if (selected) c.textPrimary else c.textSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Chip(text: String) {
    val c = LocalJaafarColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(c.glassBgSubtle)
            .border(1.dp, c.glassBorder, CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InstalledAppsDialog(
    alreadyLocked: Set<String>,
    strings: JaafarStrings,
    onDismiss: () -> Unit,
    onPick: (String, String) -> Unit
) {
    val ctx = LocalContext.current
    val apps = remember {
        val pm = ctx.packageManager
        pm.getInstalledApplications(0)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 && it.packageName != ctx.packageName && it.packageName !in alreadyLocked }
            .map { it.packageName to pm.getApplicationLabel(it).toString() }
            .sortedBy { it.second.lowercase() }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addApps) },
        text = {
            LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps) { (pkg, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onPick(pkg, label) }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun AppConfigDialog(
    config: LockedAppConfig,
    language: AppLanguage,
    strings: JaafarStrings,
    onDismiss: () -> Unit,
    onSave: (LockedAppConfig) -> Unit,
    onEmergencyDisable: () -> Unit
) {
    val c = LocalJaafarColors.current
    var mode by remember { mutableStateOf(config.mode) }
    var target by remember { mutableIntStateOf(config.targetAttempts) }
    var curve by remember { mutableStateOf(config.curve) }
    var grace by remember { mutableStateOf(config.gracePeriod) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(config.appName, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(LockMode.CHALLENGE, LockMode.STANDARD).forEach { m ->
                        ChipButton(strings.modeName(m), mode == m) { mode = m }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(LockMode.SCHEDULED, LockMode.DISGUISE).forEach { m ->
                        ChipButton(strings.modeName(m), mode == m) { mode = m }
                    }
                }
                if (mode == LockMode.CHALLENGE) {
                    Text("${strings.attemptsTarget}: $target", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = target.toFloat(),
                        onValueChange = { target = it.toInt() },
                        valueRange = 3f..20f,
                        steps = 16,
                        colors = SliderDefaults.colors(thumbColor = c.accent, activeTrackColor = c.accent)
                    )
                    Text(strings.cooldownCurve, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CooldownCurve.entries.forEach { cv ->
                            ChipButton(cv.name.lowercase().replaceFirstChar { it.uppercase() }, curve == cv) { curve = cv }
                        }
                    }
                }
                Text(strings.graceLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(GracePeriod.INSTANT, GracePeriod.FIVE_MIN, GracePeriod.SCREEN_OFF).forEach { g ->
                        ChipButton(if (language == AppLanguage.AR) g.arLabel.take(8) else g.enLabel.take(8), grace == g) { grace = g }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onEmergencyDisable) { Text(strings.emergencyOverride, color = c.danger) }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(config.copy(enabled = true, mode = mode, targetAttempts = target, curve = curve, gracePeriod = grace, attemptsDone = 0))
            }) { Text(strings.save, fontWeight = FontWeight.Bold) }
        }
    )
}

@Composable
private fun ChipButton(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = LocalJaafarColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) c.accent.copy(alpha = 0.24f) else c.glassBgSubtle)
            .border(1.dp, if (selected) c.accent else c.glassBorder, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
    }
}
