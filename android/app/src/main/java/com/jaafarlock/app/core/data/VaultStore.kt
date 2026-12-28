package com.jaafarlock.app.core.data

import android.content.Context
import android.content.SharedPreferences
import com.jaafarlock.app.core.crypto.ChallengeCrypto
import com.jaafarlock.app.core.model.AppLanguage
import com.jaafarlock.app.core.model.AppearanceMode
import com.jaafarlock.app.core.model.CooldownCurve
import com.jaafarlock.app.core.model.GracePeriod
import com.jaafarlock.app.core.model.LockMode
import com.jaafarlock.app.core.model.LockedAppConfig
import com.jaafarlock.app.core.model.ThemeId
import com.jaafarlock.app.core.model.VaultSettings
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * 100% Offline local vault storage backed by private SharedPreferences (backup excluded).
 */
class VaultStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("jaafarlock_vault_v1", Context.MODE_PRIVATE)

    fun loadSettings(): VaultSettings {
        val today = LocalDate.now().toString()
        val storedDate = prefs.getString("stats_date", today) ?: today
        val sameDay = storedDate == today
        return VaultSettings(
            themeId = runCatching { ThemeId.valueOf(prefs.getString("theme_id", ThemeId.LIQUID_GLASS.name)!!) }
                .getOrDefault(ThemeId.LIQUID_GLASS),
            appearanceMode = runCatching { AppearanceMode.valueOf(prefs.getString("appearance", AppearanceMode.DARK.name)!!) }
                .getOrDefault(AppearanceMode.DARK),
            language = runCatching { AppLanguage.valueOf(prefs.getString("lang", AppLanguage.AR.name)!!) }
                .getOrDefault(AppLanguage.AR),
            soundEnabled = prefs.getBoolean("sound", true),
            hapticsEnabled = prefs.getBoolean("haptics", true),
            selfLockEnabled = prefs.getBoolean("self_lock", true),
            masterPinSalt = prefs.getString("master_salt", "") ?: "",
            masterPinHash = prefs.getString("master_hash", "") ?: "",
            todayAttempts = if (sameDay) prefs.getInt("today_attempts", 0) else 0,
            todayResisted = if (sameDay) prefs.getInt("today_resisted", 0) else 0,
            statsDateKey = today
        )
    }

    fun saveSettings(s: VaultSettings) {
        prefs.edit()
            .putString("theme_id", s.themeId.name)
            .putString("appearance", s.appearanceMode.name)
            .putString("lang", s.language.name)
            .putBoolean("sound", s.soundEnabled)
            .putBoolean("haptics", s.hapticsEnabled)
            .putBoolean("self_lock", s.selfLockEnabled)
            .putString("master_salt", s.masterPinSalt)
            .putString("master_hash", s.masterPinHash)
            .putInt("today_attempts", s.todayAttempts)
            .putInt("today_resisted", s.todayResisted)
            .putString("stats_date", LocalDate.now().toString())
            .apply()
    }

    fun hasCustomMasterPin(): Boolean = !prefs.getString("master_hash", "").isNullOrEmpty()

    fun setMasterPin(pin: String) {
        val hashed = ChallengeCrypto.hashPin(pin)
        prefs.edit()
            .putString("master_salt", hashed.saltHex)
            .putString("master_hash", hashed.hashHex)
            .apply()
    }

    fun verifyMasterPin(pin: String): Boolean {
        val salt = prefs.getString("master_salt", "") ?: ""
        val hash = prefs.getString("master_hash", "") ?: ""
        if (hash.isEmpty()) return pin == "1234"
        return ChallengeCrypto.verify(pin, salt, hash)
    }

    fun loadLockedApps(): List<LockedAppConfig> {
        val raw = prefs.getString("locked_apps", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LockedAppConfig(
                            packageName = o.getString("pkg"),
                            appName = o.getString("name"),
                            enabled = o.optBoolean("enabled", true),
                            mode = runCatching { LockMode.valueOf(o.getString("mode")) }.getOrDefault(LockMode.CHALLENGE),
                            targetAttempts = o.optInt("target", 5).coerceIn(3, 20),
                            attemptsDone = o.optInt("done", 0),
                            curve = runCatching { CooldownCurve.valueOf(o.getString("curve")) }.getOrDefault(CooldownCurve.BALANCED),
                            gracePeriod = runCatching { GracePeriod.valueOf(o.getString("grace")) }.getOrDefault(GracePeriod.FIVE_MIN),
                            unlockedUntilMs = o.optLong("unlockedUntil", 0L),
                            scheduleStartHour = o.optInt("schStart", 22),
                            scheduleEndHour = o.optInt("schEnd", 7),
                            challengeSaltHex = o.optString("cSalt", ""),
                            challengeHashHex = o.optString("cHash", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveLockedApps(apps: List<LockedAppConfig>) {
        val arr = JSONArray()
        apps.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("pkg", a.packageName)
                    put("name", a.appName)
                    put("enabled", a.enabled)
                    put("mode", a.mode.name)
                    put("target", a.targetAttempts)
                    put("done", a.attemptsDone)
                    put("curve", a.curve.name)
                    put("grace", a.gracePeriod.name)
                    put("unlockedUntil", a.unlockedUntilMs)
                    put("schStart", a.scheduleStartHour)
                    put("schEnd", a.scheduleEndHour)
                    put("cSalt", a.challengeSaltHex)
                    put("cHash", a.challengeHashHex)
                }
            )
        }
        prefs.edit().putString("locked_apps", arr.toString()).apply()
    }

    fun upsertApp(config: LockedAppConfig) {
        upsertApps(listOf(config))
    }

    fun upsertApps(configs: List<LockedAppConfig>) {
        if (configs.isEmpty()) return
        val list = loadLockedApps().toMutableList()
        configs.forEach { config ->
            val ensured = if (config.mode == LockMode.CHALLENGE && config.challengeHashHex.isEmpty()) {
                val ch = ChallengeCrypto.generateUnrecoverableChallenge()
                config.copy(challengeSaltHex = ch.saltHex, challengeHashHex = ch.hashHex)
            } else config
            val idx = list.indexOfFirst { it.packageName == ensured.packageName }
            if (idx >= 0) list[idx] = ensured else list.add(ensured)
        }
        saveLockedApps(list)
    }

    fun removeApp(packageName: String) {
        val list = loadLockedApps().filterNot { it.packageName == packageName }
        saveLockedApps(list)
    }

    fun findApp(packageName: String): LockedAppConfig? =
        loadLockedApps().firstOrNull { it.packageName == packageName }

    fun incrementTodayAttempt() {
        val s = loadSettings()
        saveSettings(s.copy(todayAttempts = s.todayAttempts + 1))
    }

    fun incrementTodayResisted() {
        val s = loadSettings()
        saveSettings(s.copy(todayResisted = s.todayResisted + 1))
    }

    fun resetTodayStats() {
        val s = loadSettings()
        saveSettings(s.copy(todayAttempts = 0, todayResisted = 0))
    }

    fun relockScreenOffApps() {
        val updated = loadLockedApps().map { app ->
            if (app.gracePeriod == GracePeriod.SCREEN_OFF && app.unlockedUntilMs == -1L) {
                app.copy(unlockedUntilMs = 0L)
            } else app
        }
        saveLockedApps(updated)
    }
}
