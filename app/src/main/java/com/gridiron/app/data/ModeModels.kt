package com.gridiron.app.data

enum class PhoneMode {
    NORMAL,
    BUSY,
    HARDCORE,
    KIDS,
}

enum class AppFilterMode {
    BLOCKLIST,
    ALLOWLIST,
}

data class YoutubeGuardConfig(
    val blockSettings: Boolean = true,
    val blockAccountMenu: Boolean = true,
    val blockShorts: Boolean = true,
    val blockComments: Boolean = false,
    val blockSearch: Boolean = false,
)

data class WebGuardConfig(
    val blockIncognito: Boolean = true,
    val blockedKeywords: Set<String> = DEFAULT_KIDS_KEYWORDS,
)

data class KidsRuleConfig(
    val appFilterMode: AppFilterMode = AppFilterMode.BLOCKLIST,
    val blockedPackages: Set<String> = DEFAULT_KIDS_BLOCKED_PACKAGES,
    val allowedPackages: Set<String> = emptySet(),
    val youtubeGuard: YoutubeGuardConfig = YoutubeGuardConfig(),
    val webGuard: WebGuardConfig = WebGuardConfig(),
    val sessionDurationMinutes: Int = 0,
)

data class BusyRuleConfig(
    val blockedPackages: Set<String> = DEFAULT_DISTRACTION_PACKAGES,
    val blockShorts: Boolean = true,
    val blockedKeywords: Set<String> = emptySet(),
    val enableDnd: Boolean = false,
)

data class HardcoreRuleConfig(
    val blockedPackages: Set<String> = DEFAULT_DISTRACTION_PACKAGES,
    val blockShorts: Boolean = true,
    val blockedKeywords: Set<String> = emptySet(),
    val lockDurationMinutes: Int = 30,
    val enableGrayscale: Boolean = true,
    val enableDnd: Boolean = true,
)

data class GridIronState(
    val activeMode: PhoneMode = PhoneMode.NORMAL,
    val hasPin: Boolean = false,
    val appThemeId: String = "system",
    val kidsSessionEndsAtMs: Long? = null,
    val hardcoreLockEndsAtMs: Long? = null,
    val kidsRules: KidsRuleConfig = KidsRuleConfig(),
    val busyRules: BusyRuleConfig = BusyRuleConfig(),
    val hardcoreRules: HardcoreRuleConfig = HardcoreRuleConfig(),
)

val DEFAULT_KIDS_BLOCKED_PACKAGES: Set<String> = setOf(
    "com.android.vending",
    "com.android.settings",
    "com.google.android.packageinstaller",
    "com.android.packageinstaller",
    "com.android.permissioncontroller",
)

val DEFAULT_DISTRACTION_PACKAGES: Set<String> = setOf(
    "com.instagram.android",
    "com.zhiliaoapp.musically",
    "com.ss.android.ugc.trill",
    "com.reddit.frontpage",
    "com.twitter.android",
)

val DEFAULT_KIDS_KEYWORDS: Set<String> = setOf(
    "porn",
    "xxx",
    "nsfw",
    "gambling",
    "casino",
)
