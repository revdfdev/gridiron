package com.gridiron.app.guard

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.gridiron.app.data.GridIronRepository
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.ui.guard.GuardLockActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GridIronAccessibilityService : AccessibilityService() {

    private lateinit var repository: GridIronRepository
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val nodeEvents = Channel<AccessibilityEvent>(Channel.CONFLATED) { dropped ->
        dropped.recycle()
    }

    @Volatile
    private var lastActionAtMs: Long = 0L

    @Volatile
    private var cachedLauncherPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        repository = GridIronRepository.getInstance(applicationContext)
        cachedLauncherPackage = resolveDefaultLauncherPackage()
        SystemEffectsController.syncForState(this, repository.expireHardcoreIfDue())
        startNodeWorker()
        startTimerEnforcer()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString().orEmpty()
        if (pkg.isBlank()) return

        val state = try {
            repository.expireHardcoreIfDue()
        } catch (_: Exception) {
            return
        }

        if (state.activeMode == PhoneMode.NORMAL) {
            SystemEffectsController.syncForState(this, state)
            return
        }

        try {
            if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                val snapshot = ScreenSnapshot(
                    packageName = pkg,
                    className = event.className?.toString(),
                    isLauncher = pkg == cachedLauncherPackage,
                )
                val action = GuardDecisionEngine.evaluate(
                    state = state,
                    snapshot = snapshot,
                    nowMs = System.currentTimeMillis(),
                    ownPackageName = packageName,
                )
                if (action != GuardAction.Allow) {
                    performGuardAction(action, pkg)
                    return
                }
            }

            if (shouldInspectContent(state.activeMode, pkg)) {
                val copy = AccessibilityEvent.obtain(event)
                if (nodeEvents.trySend(copy).isFailure) {
                    copy.recycle()
                }
            }
        } catch (_: Exception) {
            // Keep accessibility service alive if an OEM event payload is malformed.
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        serviceScope.cancel()
        nodeEvents.close()
        super.onDestroy()
    }

    private fun startTimerEnforcer() {
        serviceScope.launch {
            while (isActive) {
                delay(TIMER_CHECK_INTERVAL_MS)
                try {
                    val state = repository.expireHardcoreIfDue()
                    SystemEffectsController.syncForState(this@GridIronAccessibilityService, state)

                    val kidsEndsAt = state.kidsSessionEndsAtMs
                    if (state.activeMode == PhoneMode.KIDS &&
                        kidsEndsAt != null &&
                        System.currentTimeMillis() >= kidsEndsAt
                    ) {
                        val activePkg = rootInActiveWindow?.packageName?.toString().orEmpty()
                        if (activePkg.isNotBlank() &&
                            activePkg != packageName &&
                            activePkg != cachedLauncherPackage &&
                            activePkg != "com.android.systemui"
                        ) {
                            performGuardAction(GuardAction.SessionExpired, activePkg)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Keep timer loop alive across transient window-state errors.
                }
            }
        }
    }

    private fun startNodeWorker() {
        serviceScope.launch {
            for (event in nodeEvents) {
                try {
                    inspectActiveWindow(event)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Ignore transient node tree errors while windows animate.
                } finally {
                    event.recycle()
                }
            }
        }
    }

    private fun inspectActiveWindow(event: AccessibilityEvent) {
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: event.packageName?.toString().orEmpty()
        if (pkg.isBlank()) return

        val state = repository.currentState()
        if (state.activeMode == PhoneMode.NORMAL || !shouldInspectContent(state.activeMode, pkg)) {
            return
        }

        val collectedIds = HashSet<String>(32)
        val collectedTexts = ArrayList<String>(32)
        var urlText: String? = null
        var toolbarTitle: String? = null

        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        queue.add(root to 0)
        var visited = 0

        while (queue.isNotEmpty() && visited < MAX_NODES_VISITED) {
            val (node, depth) = queue.removeFirst()
            visited++

            val viewId = node.viewIdResourceName
            if (!viewId.isNullOrBlank()) {
                collectedIds.add(viewId)
                if (urlText == null && isUrlBarId(viewId)) {
                    urlText = node.text?.toString()
                }
                if (toolbarTitle == null && isToolbarTitleId(viewId)) {
                    toolbarTitle = node.text?.toString()
                }
            }

            val text = node.text?.toString()
            if (!text.isNullOrBlank() && collectedTexts.size < MAX_TEXTS_COLLECTED) {
                collectedTexts.add(text)
            }
            val desc = node.contentDescription?.toString()
            if (!desc.isNullOrBlank() && collectedTexts.size < MAX_TEXTS_COLLECTED) {
                collectedTexts.add(desc)
            }

            if (depth < MAX_TREE_DEPTH) {
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { child ->
                        queue.add(child to (depth + 1))
                    }
                }
            }
        }

        val snapshot = ScreenSnapshot(
            packageName = pkg,
            className = event.className?.toString(),
            urlText = urlText,
            toolbarTitle = toolbarTitle,
            visibleViewIds = collectedIds,
            visibleTexts = collectedTexts,
            isLauncher = pkg == cachedLauncherPackage,
        )

        val action = GuardDecisionEngine.evaluate(
            state = state,
            snapshot = snapshot,
            nowMs = System.currentTimeMillis(),
            ownPackageName = packageName,
        )
        if (action != GuardAction.Allow) {
            performGuardAction(action, pkg)
        }
    }

    private fun performGuardAction(action: GuardAction, blockedPackage: String) {
        val nowElapsed = SystemClock.elapsedRealtime()
        if (nowElapsed - lastActionAtMs < ACTION_COOLDOWN_MS) return
        lastActionAtMs = nowElapsed

        when (action) {
            GuardAction.Allow -> Unit
            GuardAction.SilentHome -> performGlobalAction(GLOBAL_ACTION_HOME)
            GuardAction.SilentBack -> performGlobalAction(GLOBAL_ACTION_BACK)
            GuardAction.SessionExpired -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                launchGuardLock(mode = PhoneMode.KIDS, expired = true, blockedPackage = blockedPackage)
            }
            is GuardAction.BlockOverlay -> {
                performGlobalAction(GLOBAL_ACTION_HOME)
                launchGuardLock(mode = action.mode, expired = false, blockedPackage = blockedPackage)
            }
        }
    }

    private fun launchGuardLock(mode: PhoneMode, expired: Boolean, blockedPackage: String) {
        val intent = Intent(this, GuardLockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(GuardLockActivity.EXTRA_MODE, mode.name)
            putExtra(GuardLockActivity.EXTRA_EXPIRED, expired)
            putExtra(GuardLockActivity.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        startActivity(intent)
    }

    private fun shouldInspectContent(mode: PhoneMode, pkg: String): Boolean {
        if (mode == PhoneMode.NORMAL) return false
        return pkg == GuardDecisionEngine.YOUTUBE_PACKAGE || pkg in GuardDecisionEngine.BROWSER_PACKAGES
    }

    private fun isUrlBarId(viewId: String): Boolean =
        viewId.endsWith(":id/url_bar") ||
            viewId.endsWith(":id/location_bar_edit_text") ||
            viewId.endsWith(":id/mozac_browser_toolbar_url_view") ||
            viewId.endsWith(":id/search_box_text")

    private fun isToolbarTitleId(viewId: String): Boolean =
        viewId.endsWith(":id/toolbar_title") ||
            viewId == "android:id/action_bar_title"

    private fun resolveDefaultLauncherPackage(): String? {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName
    }

    companion object {
        private const val ACTION_COOLDOWN_MS = 650L
        private const val TIMER_CHECK_INTERVAL_MS = 10_000L
        private const val MAX_NODES_VISITED = 200
        private const val MAX_TREE_DEPTH = 16
        private const val MAX_TEXTS_COLLECTED = 40
    }
}
