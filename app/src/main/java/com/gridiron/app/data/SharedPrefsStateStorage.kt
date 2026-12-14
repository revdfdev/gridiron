package com.gridiron.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SharedPrefsStateStorage(context: Context) : StateStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadState(): GridIronState {
        val activeMode = enumOrDefault(prefs.getString(KEY_ACTIVE_MODE, null), PhoneMode.NORMAL)
        val pinHash = prefs.getString(KEY_PIN_HASH, null)
        val appThemeId = prefs.getString(KEY_APP_THEME_ID, "system") ?: "system"
        val kidsEndsAt = prefs.getLong(KEY_KIDS_ENDS_AT, -1L).takeIf { it > 0L }
        val hardcoreEndsAt = prefs.getLong(KEY_HARDCORE_ENDS_AT, -1L).takeIf { it > 0L }

        val kidsRules = KidsRuleConfig(
            appFilterMode = enumOrDefault(prefs.getString(KEY_KIDS_FILTER_MODE, null), AppFilterMode.BLOCKLIST),
            blockedPackages = prefs.getStringSet(KEY_KIDS_BLOCKED_PKGS, null)?.toSet() ?: DEFAULT_KIDS_BLOCKED_PACKAGES,
            allowedPackages = prefs.getStringSet(KEY_KIDS_ALLOWED_PKGS, null)?.toSet() ?: emptySet(),
            youtubeGuard = YoutubeGuardConfig(
                blockSettings = prefs.getBoolean(KEY_YT_BLOCK_SETTINGS, true),
                blockAccountMenu = prefs.getBoolean(KEY_YT_BLOCK_ACCOUNT, true),
                blockShorts = prefs.getBoolean(KEY_YT_BLOCK_SHORTS, true),
                blockComments = prefs.getBoolean(KEY_YT_BLOCK_COMMENTS, false),
                blockSearch = prefs.getBoolean(KEY_YT_BLOCK_SEARCH, false),
            ),
            webGuard = WebGuardConfig(
                blockIncognito = prefs.getBoolean(KEY_WEB_BLOCK_INCOGNITO, true),
                blockedKeywords = prefs.getStringSet(KEY_KIDS_KEYWORDS, null)?.toSet() ?: DEFAULT_KIDS_KEYWORDS,
            ),
            sessionDurationMinutes = prefs.getInt(KEY_KIDS_DURATION_MIN, 0).coerceAtLeast(0),
        )

        val busyRules = BusyRuleConfig(
            blockedPackages = prefs.getStringSet(KEY_BUSY_BLOCKED_PKGS, null)?.toSet() ?: DEFAULT_DISTRACTION_PACKAGES,
            blockShorts = prefs.getBoolean(KEY_BUSY_BLOCK_SHORTS, true),
            blockedKeywords = prefs.getStringSet(KEY_BUSY_KEYWORDS, null)?.toSet() ?: emptySet(),
            enableDnd = prefs.getBoolean(KEY_BUSY_ENABLE_DND, false),
        )

        val hardcoreRules = HardcoreRuleConfig(
            blockedPackages = prefs.getStringSet(KEY_HARDCORE_BLOCKED_PKGS, null)?.toSet() ?: DEFAULT_DISTRACTION_PACKAGES,
            blockShorts = prefs.getBoolean(KEY_HARDCORE_BLOCK_SHORTS, true),
            blockedKeywords = prefs.getStringSet(KEY_HARDCORE_KEYWORDS, null)?.toSet() ?: emptySet(),
            lockDurationMinutes = prefs.getInt(KEY_HARDCORE_DURATION_MIN, 30).coerceAtLeast(0),
            enableGrayscale = prefs.getBoolean(KEY_HARDCORE_ENABLE_GRAYSCALE, true),
            enableDnd = prefs.getBoolean(KEY_HARDCORE_ENABLE_DND, true),
        )

        return GridIronState(
            activeMode = activeMode,
            hasPin = !pinHash.isNullOrBlank(),
            appThemeId = appThemeId,
            kidsSessionEndsAtMs = kidsEndsAt,
            hardcoreLockEndsAtMs = hardcoreEndsAt,
            kidsRules = kidsRules,
            busyRules = busyRules,
            hardcoreRules = hardcoreRules,
        )
    }

    override fun saveState(state: GridIronState) {
        prefs.edit {
            putString(KEY_ACTIVE_MODE, state.activeMode.name)
            putString(KEY_APP_THEME_ID, state.appThemeId)
            putLong(KEY_KIDS_ENDS_AT, state.kidsSessionEndsAtMs ?: -1L)
            putLong(KEY_HARDCORE_ENDS_AT, state.hardcoreLockEndsAtMs ?: -1L)

            putString(KEY_KIDS_FILTER_MODE, state.kidsRules.appFilterMode.name)
            putStringSet(KEY_KIDS_BLOCKED_PKGS, state.kidsRules.blockedPackages)
            putStringSet(KEY_KIDS_ALLOWED_PKGS, state.kidsRules.allowedPackages)
            putBoolean(KEY_YT_BLOCK_SETTINGS, state.kidsRules.youtubeGuard.blockSettings)
            putBoolean(KEY_YT_BLOCK_ACCOUNT, state.kidsRules.youtubeGuard.blockAccountMenu)
            putBoolean(KEY_YT_BLOCK_SHORTS, state.kidsRules.youtubeGuard.blockShorts)
            putBoolean(KEY_YT_BLOCK_COMMENTS, state.kidsRules.youtubeGuard.blockComments)
            putBoolean(KEY_YT_BLOCK_SEARCH, state.kidsRules.youtubeGuard.blockSearch)
            putBoolean(KEY_WEB_BLOCK_INCOGNITO, state.kidsRules.webGuard.blockIncognito)
            putStringSet(KEY_KIDS_KEYWORDS, state.kidsRules.webGuard.blockedKeywords)
            putInt(KEY_KIDS_DURATION_MIN, state.kidsRules.sessionDurationMinutes)

            putStringSet(KEY_BUSY_BLOCKED_PKGS, state.busyRules.blockedPackages)
            putBoolean(KEY_BUSY_BLOCK_SHORTS, state.busyRules.blockShorts)
            putStringSet(KEY_BUSY_KEYWORDS, state.busyRules.blockedKeywords)
            putBoolean(KEY_BUSY_ENABLE_DND, state.busyRules.enableDnd)

            putStringSet(KEY_HARDCORE_BLOCKED_PKGS, state.hardcoreRules.blockedPackages)
            putBoolean(KEY_HARDCORE_BLOCK_SHORTS, state.hardcoreRules.blockShorts)
            putStringSet(KEY_HARDCORE_KEYWORDS, state.hardcoreRules.blockedKeywords)
            putInt(KEY_HARDCORE_DURATION_MIN, state.hardcoreRules.lockDurationMinutes)
            putBoolean(KEY_HARDCORE_ENABLE_GRAYSCALE, state.hardcoreRules.enableGrayscale)
            putBoolean(KEY_HARDCORE_ENABLE_DND, state.hardcoreRules.enableDnd)
        }
    }

    override fun loadPinHash(): String? = prefs.getString(KEY_PIN_HASH, null)

    override fun savePinHash(hash: String) {
        prefs.edit { putString(KEY_PIN_HASH, hash) }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return try {
            enumValueOf<T>(raw)
        } catch (_: IllegalArgumentException) {
            fallback
        }
    }

    companion object {
        const val PREFS_NAME = "gridiron_state"

        private const val KEY_ACTIVE_MODE = "active_mode"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_APP_THEME_ID = "app_theme_id"
        private const val KEY_KIDS_ENDS_AT = "kids_ends_at"
        private const val KEY_HARDCORE_ENDS_AT = "hardcore_ends_at"

        private const val KEY_KIDS_FILTER_MODE = "kids_filter_mode"
        private const val KEY_KIDS_BLOCKED_PKGS = "kids_blocked_pkgs"
        private const val KEY_KIDS_ALLOWED_PKGS = "kids_allowed_pkgs"
        private const val KEY_YT_BLOCK_SETTINGS = "yt_block_settings"
        private const val KEY_YT_BLOCK_ACCOUNT = "yt_block_account"
        private const val KEY_YT_BLOCK_SHORTS = "yt_block_shorts"
        private const val KEY_YT_BLOCK_COMMENTS = "yt_block_comments"
        private const val KEY_YT_BLOCK_SEARCH = "yt_block_search"
        private const val KEY_WEB_BLOCK_INCOGNITO = "web_block_incognito"
        private const val KEY_KIDS_KEYWORDS = "kids_keywords"
        private const val KEY_KIDS_DURATION_MIN = "kids_duration_min"

        private const val KEY_BUSY_BLOCKED_PKGS = "busy_blocked_pkgs"
        private const val KEY_BUSY_BLOCK_SHORTS = "busy_block_shorts"
        private const val KEY_BUSY_KEYWORDS = "busy_keywords"
        private const val KEY_BUSY_ENABLE_DND = "busy_enable_dnd"

        private const val KEY_HARDCORE_BLOCKED_PKGS = "hardcore_blocked_pkgs"
        private const val KEY_HARDCORE_BLOCK_SHORTS = "hardcore_block_shorts"
        private const val KEY_HARDCORE_KEYWORDS = "hardcore_keywords"
        private const val KEY_HARDCORE_DURATION_MIN = "hardcore_duration_min"
        private const val KEY_HARDCORE_ENABLE_GRAYSCALE = "hardcore_enable_grayscale"
        private const val KEY_HARDCORE_ENABLE_DND = "hardcore_enable_dnd"
    }
}
