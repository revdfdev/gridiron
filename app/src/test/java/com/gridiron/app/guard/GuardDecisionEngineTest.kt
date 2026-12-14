package com.gridiron.app.guard

import com.gridiron.app.data.AppFilterMode
import com.gridiron.app.data.GridIronState
import com.gridiron.app.data.KidsRuleConfig
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.data.WebGuardConfig
import com.gridiron.app.data.YoutubeGuardConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class GuardDecisionEngineTest {
    private val kidsState = GridIronState(
        activeMode = PhoneMode.KIDS,
        hasPin = true,
        kidsRules = KidsRuleConfig(
            appFilterMode = AppFilterMode.BLOCKLIST,
            youtubeGuard = YoutubeGuardConfig(
                blockSettings = true,
                blockAccountMenu = true,
                blockShorts = true,
            ),
            webGuard = WebGuardConfig(
                blockIncognito = true,
                blockedKeywords = setOf("porn", "casino"),
            ),
        ),
    )

    @Test
    fun kidsModeSilentlyBlocksPlayStoreAndSettings() {
        assertEquals(
            GuardAction.SilentHome,
            GuardDecisionEngine.evaluate(kidsState, ScreenSnapshot("com.android.vending"), nowMs = 100L),
        )
        assertEquals(
            GuardAction.SilentHome,
            GuardDecisionEngine.evaluate(kidsState, ScreenSnapshot("com.android.settings"), nowMs = 100L),
        )
        assertEquals(
            GuardAction.Allow,
            GuardDecisionEngine.evaluate(kidsState, ScreenSnapshot("com.google.android.youtube"), nowMs = 100L),
        )
    }

    @Test
    fun kidsModeAllowlistBlocksUnapprovedAppsButAllowsLauncherAndSelf() {
        val allowlistState = kidsState.copy(
            kidsRules = kidsState.kidsRules.copy(
                appFilterMode = AppFilterMode.ALLOWLIST,
                allowedPackages = setOf("com.google.android.youtube"),
            )
        )
        assertEquals(
            GuardAction.Allow,
            GuardDecisionEngine.evaluate(allowlistState, ScreenSnapshot("com.google.android.youtube"), nowMs = 100L),
        )
        assertEquals(
            GuardAction.Allow,
            GuardDecisionEngine.evaluate(allowlistState, ScreenSnapshot("com.android.launcher3", isLauncher = true), nowMs = 100L),
        )
        assertEquals(
            GuardAction.Allow,
            GuardDecisionEngine.evaluate(allowlistState, ScreenSnapshot("com.gridiron.app"), nowMs = 100L),
        )
        assertEquals(
            GuardAction.SilentHome,
            GuardDecisionEngine.evaluate(allowlistState, ScreenSnapshot("com.android.chrome"), nowMs = 100L),
        )
    }

    @Test
    fun kidsModeSilentlyBacksOutOfYoutubeSettingsAccountAndShorts() {
        assertEquals(
            GuardAction.SilentBack,
            GuardDecisionEngine.evaluate(
                kidsState,
                ScreenSnapshot(
                    packageName = GuardDecisionEngine.YOUTUBE_PACKAGE,
                    toolbarTitle = "Settings",
                ),
                nowMs = 100L,
            ),
        )
        assertEquals(
            GuardAction.SilentBack,
            GuardDecisionEngine.evaluate(
                kidsState,
                ScreenSnapshot(
                    packageName = GuardDecisionEngine.YOUTUBE_PACKAGE,
                    visibleTexts = listOf("Turn on Incognito"),
                ),
                nowMs = 100L,
            ),
        )
        assertEquals(
            GuardAction.SilentBack,
            GuardDecisionEngine.evaluate(
                kidsState,
                ScreenSnapshot(
                    packageName = GuardDecisionEngine.YOUTUBE_PACKAGE,
                    visibleViewIds = setOf("com.google.android.youtube:id/reel_recycler"),
                ),
                nowMs = 100L,
            ),
        )
    }

    @Test
    fun kidsModeBlocksBrowserIncognitoAndKeywords() {
        assertEquals(
            GuardAction.SilentBack,
            GuardDecisionEngine.evaluate(
                kidsState,
                ScreenSnapshot(
                    packageName = "com.android.chrome",
                    visibleTexts = listOf("You've gone incognito"),
                ),
                nowMs = 100L,
            ),
        )
        assertEquals(
            GuardAction.SilentBack,
            GuardDecisionEngine.evaluate(
                kidsState,
                ScreenSnapshot(
                    packageName = "com.android.chrome",
                    urlText = "https://example-casino.com/play",
                ),
                nowMs = 100L,
            ),
        )
    }

    @Test
    fun busyModeShowsOverlayForDistractionsWhileNormalAllowsAll() {
        val busyState = GridIronState(activeMode = PhoneMode.BUSY)
        assertEquals(
            GuardAction.BlockOverlay(PhoneMode.BUSY),
            GuardDecisionEngine.evaluate(busyState, ScreenSnapshot("com.instagram.android"), nowMs = 100L),
        )

        val normalState = GridIronState(activeMode = PhoneMode.NORMAL)
        assertEquals(
            GuardAction.Allow,
            GuardDecisionEngine.evaluate(normalState, ScreenSnapshot("com.android.vending"), nowMs = 100L),
        )
    }
}
