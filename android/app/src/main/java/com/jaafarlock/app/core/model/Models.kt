package com.jaafarlock.app.core.model

enum class ThemeId(val displayName: String, val arDesc: String, val enDesc: String) {
    LIQUID_GLASS("Liquid Glass", "زجاج شفاف سائل", "Crystal iOS glass"),
    AURORA("Aurora", "شفق قطبي ناعم", "Northern lights glow"),
    OBSIDIAN("Obsidian", "تيتانيوم مطفي فاخر", "Matte titanium"),
    CHAMPAGNE("Champagne", "ذهبي وردي زجاجي", "Warm rose glass"),
    SAPPHIRE("Sapphire", "ياقوتي ليلي عميق", "Midnight sapphire"),
    EMERALD("Emerald", "زمردي مخملي", "Velvet emerald")
}

enum class AppearanceMode { LIGHT, DARK, OLED }

enum class AppLanguage { AR, EN }

enum class LockMode { CHALLENGE, STANDARD, SCHEDULED, DISGUISE }

enum class CooldownCurve(val delaysSeconds: IntArray, val arLabel: String, val enLabel: String) {
    GENTLE(intArrayOf(3, 7, 12, 20, 30), "خفيف (3→7→12→20ث)", "Gentle (3→7→12→20s)"),
    BALANCED(intArrayOf(5, 15, 30, 60, 90), "متوازن (5→15→30→60ث)", "Balanced (5→15→30→60s)"),
    STRICT(intArrayOf(10, 25, 45, 90, 120), "صارم (10→25→45→90ث)", "Strict (10→25→45→90s)");

    fun delayForAttempt(attemptIndex: Int): Int {
        val idx = (attemptIndex - 1).coerceIn(0, delaysSeconds.lastIndex)
        return delaysSeconds[idx]
    }
}

enum class GracePeriod(val seconds: Int, val arLabel: String, val enLabel: String) {
    INSTANT(0, "فوري عند الخروج", "Instant on exit"),
    ONE_MIN(60, "دقيقة واحدة", "1 minute"),
    FIVE_MIN(300, "5 دقائق", "5 minutes"),
    FIFTEEN_MIN(900, "15 دقيقة", "15 minutes"),
    SCREEN_OFF(-1, "حتى إغلاق الشاشة", "Until screen off")
}

data class LockedAppConfig(
    val packageName: String,
    val appName: String,
    val enabled: Boolean = true,
    val mode: LockMode = LockMode.CHALLENGE,
    val targetAttempts: Int = 5,
    val attemptsDone: Int = 0,
    val curve: CooldownCurve = CooldownCurve.BALANCED,
    val gracePeriod: GracePeriod = GracePeriod.FIVE_MIN,
    val unlockedUntilMs: Long = 0L,
    val scheduleStartHour: Int = 22,
    val scheduleEndHour: Int = 7,
    val challengeSaltHex: String = "",
    val challengeHashHex: String = ""
) {
    fun isGraceActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        return when {
            gracePeriod == GracePeriod.SCREEN_OFF && unlockedUntilMs == -1L -> true
            unlockedUntilMs > nowMs -> true
            else -> false
        }
    }

    fun isWithinSchedule(currentHour: Int): Boolean {
        return if (scheduleStartHour <= scheduleEndHour) {
            currentHour in scheduleStartHour until scheduleEndHour
        } else {
            currentHour >= scheduleStartHour || currentHour < scheduleEndHour
        }
    }
}

data class VaultSettings(
    val themeId: ThemeId = ThemeId.LIQUID_GLASS,
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val language: AppLanguage = AppLanguage.AR,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val selfLockEnabled: Boolean = true,
    val masterPinHash: String = "",
    val masterPinSalt: String = "",
    val todayAttempts: Int = 0,
    val todayResisted: Int = 0,
    val statsDateKey: String = ""
)
