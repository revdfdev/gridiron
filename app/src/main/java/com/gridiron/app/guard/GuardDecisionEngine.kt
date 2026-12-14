package com.gridiron.app.guard

import com.gridiron.app.data.AppFilterMode
import com.gridiron.app.data.GridIronState
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.data.YoutubeGuardConfig

sealed interface GuardAction {
    data object Allow : GuardAction
    data object SilentHome : GuardAction
    data object SilentBack : GuardAction
    data object SessionExpired : GuardAction
    data class BlockOverlay(val mode: PhoneMode) : GuardAction
}

data class ScreenSnapshot(
    val packageName: String,
    val className: String? = null,
    val urlText: String? = null,
    val toolbarTitle: String? = null,
    val visibleViewIds: Set<String> = emptySet(),
    val visibleTexts: List<String> = emptyList(),
    val isLauncher: Boolean = false,
)

object GuardDecisionEngine {
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    val BROWSER_PACKAGES: Set<String> = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "com.brave.browser",
        "com.microsoft.emmx",
        "com.opera.browser",
    )

    private val ALWAYS_SAFE_PACKAGES: Set<String> = setOf(
        "com.android.systemui",
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.server.telecom",
    )

    private val YT_SETTINGS_CLASSES: Set<String> = setOf(
        "com.google.android.apps.youtube.app.settings.SettingsActivity",
        "com.google.android.libraries.youtube.mdx.tvsignin.TvSignInActivity",
    )

    private val YT_SETTINGS_TITLES: Set<String> = setOf(
        "settings",
        "general",
        "autoplay",
        "data saving",
        "manage all history",
        "your data in youtube",
        "parental settings",
    )

    private val YT_ACCOUNT_VIEW_IDS: Set<String> = setOf(
        "$YOUTUBE_PACKAGE:id/account_switcher_header",
        "$YOUTUBE_PACKAGE:id/incognito_item",
    )

    private val YT_ACCOUNT_TEXTS: Set<String> = setOf(
        "turn on incognito",
        "switch account",
        "manage your google account",
        "add account",
    )

    private val YT_SHORTS_VIEW_IDS: Set<String> = setOf(
        "$YOUTUBE_PACKAGE:id/reel_recycler",
        "$YOUTUBE_PACKAGE:id/reel_watch_fragment_root",
        "$YOUTUBE_PACKAGE:id/shorts_player_container",
    )

    private val INCOGNITO_INDICATORS: Set<String> = setOf(
        "you’ve gone incognito",
        "you've gone incognito",
        "new incognito tab",
        "secret mode",
        "private browsing",
    )

    fun evaluate(
        state: GridIronState,
        snapshot: ScreenSnapshot,
        nowMs: Long,
        ownPackageName: String = "com.gridiron.app",
    ): GuardAction {
        val pkg = snapshot.packageName
        if (pkg.isBlank() || pkg == ownPackageName || pkg in ALWAYS_SAFE_PACKAGES || snapshot.isLauncher) {
            return GuardAction.Allow
        }

        return when (state.activeMode) {
            PhoneMode.NORMAL -> GuardAction.Allow
            PhoneMode.KIDS -> evaluateKids(state, snapshot, nowMs)
            PhoneMode.BUSY -> evaluateAdultFocus(
                mode = PhoneMode.BUSY,
                blockedPackages = state.busyRules.blockedPackages,
                blockShorts = state.busyRules.blockShorts,
                blockedKeywords = state.busyRules.blockedKeywords,
                snapshot = snapshot,
            )
            PhoneMode.HARDCORE -> evaluateAdultFocus(
                mode = PhoneMode.HARDCORE,
                blockedPackages = state.hardcoreRules.blockedPackages,
                blockShorts = state.hardcoreRules.blockShorts,
                blockedKeywords = state.hardcoreRules.blockedKeywords,
                snapshot = snapshot,
            )
        }
    }

    private fun evaluateKids(
        state: GridIronState,
        snapshot: ScreenSnapshot,
        nowMs: Long,
    ): GuardAction {
        val endsAt = state.kidsSessionEndsAtMs
        if (endsAt != null && nowMs >= endsAt) {
            return GuardAction.SessionExpired
        }

        val rules = state.kidsRules
        val appBlocked = when (rules.appFilterMode) {
            AppFilterMode.BLOCKLIST -> snapshot.packageName in rules.blockedPackages
            AppFilterMode.ALLOWLIST -> snapshot.packageName !in rules.allowedPackages
        }
        if (appBlocked) {
            return GuardAction.SilentHome
        }

        if (snapshot.packageName == YOUTUBE_PACKAGE && isYoutubeRestricted(snapshot, rules.youtubeGuard)) {
            return GuardAction.SilentBack
        }

        if (snapshot.packageName in BROWSER_PACKAGES) {
            if (rules.webGuard.blockIncognito && isIncognitoVisible(snapshot)) {
                return GuardAction.SilentBack
            }
            if (matchesKeyword(snapshot.urlText, rules.webGuard.blockedKeywords)) {
                return GuardAction.SilentBack
            }
        }

        return GuardAction.Allow
    }

    private fun evaluateAdultFocus(
        mode: PhoneMode,
        blockedPackages: Set<String>,
        blockShorts: Boolean,
        blockedKeywords: Set<String>,
        snapshot: ScreenSnapshot,
    ): GuardAction {
        if (snapshot.packageName in blockedPackages) {
            return GuardAction.BlockOverlay(mode)
        }
        if (blockShorts && snapshot.packageName == YOUTUBE_PACKAGE && isYoutubeShortsVisible(snapshot)) {
            return GuardAction.SilentBack
        }
        if (snapshot.packageName in BROWSER_PACKAGES && matchesKeyword(snapshot.urlText, blockedKeywords)) {
            return GuardAction.BlockOverlay(mode)
        }
        return GuardAction.Allow
    }

    private fun isYoutubeRestricted(snapshot: ScreenSnapshot, guard: YoutubeGuardConfig): Boolean {
        if (guard.blockSettings) {
            if (snapshot.className in YT_SETTINGS_CLASSES ||
                snapshot.className?.contains("SettingsActivity", ignoreCase = true) == true
            ) {
                return true
            }
            val title = snapshot.toolbarTitle?.trim()?.lowercase()
            if (title != null && title in YT_SETTINGS_TITLES) {
                return true
            }
        }

        if (guard.blockAccountMenu) {
            if (snapshot.visibleViewIds.any { it in YT_ACCOUNT_VIEW_IDS }) {
                return true
            }
            if (snapshot.visibleTexts.any { it.trim().lowercase() in YT_ACCOUNT_TEXTS }) {
                return true
            }
        }

        if (guard.blockShorts && isYoutubeShortsVisible(snapshot)) {
            return true
        }

        if (guard.blockComments) {
            val commentsOpen = "$YOUTUBE_PACKAGE:id/engagement_panel_content" in snapshot.visibleViewIds &&
                snapshot.visibleTexts.any { it.trim().equals("Comments", ignoreCase = true) }
            if (commentsOpen) return true
        }

        if (guard.blockSearch && "$YOUTUBE_PACKAGE:id/search_edit_text" in snapshot.visibleViewIds) {
            return true
        }

        return false
    }

    private fun isYoutubeShortsVisible(snapshot: ScreenSnapshot): Boolean =
        snapshot.visibleViewIds.any { it in YT_SHORTS_VIEW_IDS }

    private fun isIncognitoVisible(snapshot: ScreenSnapshot): Boolean =
        snapshot.visibleTexts.any { text ->
            val lower = text.trim().lowercase()
            INCOGNITO_INDICATORS.any { indicator -> lower.contains(indicator) }
        }

    private fun matchesKeyword(urlText: String?, keywords: Set<String>): Boolean {
        if (urlText.isNullOrBlank() || keywords.isEmpty()) return false
        val normalizedUrl = urlText.trim().lowercase()
        return keywords.any { kw -> kw.isNotBlank() && normalizedUrl.contains(kw) }
    }
}
