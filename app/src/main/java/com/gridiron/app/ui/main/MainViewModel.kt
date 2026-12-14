package com.gridiron.app.ui.main

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.service.quicksettings.TileService
import androidx.biometric.BiometricManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gridiron.app.data.AppFilterMode
import com.gridiron.app.data.DEFAULT_DISTRACTION_PACKAGES
import com.gridiron.app.data.DEFAULT_KIDS_BLOCKED_PACKAGES
import com.gridiron.app.data.DEFAULT_KIDS_KEYWORDS
import com.gridiron.app.data.GridIronRepository
import com.gridiron.app.data.GridIronState
import com.gridiron.app.data.ModeSwitchResult
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.guard.GridIronAccessibilityService
import com.gridiron.app.guard.GridIronTileService
import com.gridiron.app.guard.SystemEffectsController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

enum class MainTab {
    MODES,
    RULES,
    SETTINGS,
}

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
)

data class MainUiState(
    val gridIron: GridIronState = GridIronState(),
    val selectedTab: MainTab = MainTab.MODES,
    val isAccessibilityEnabled: Boolean = false,
    val hasNotificationPolicyAccess: Boolean = false,
    val hasWriteSecureSettings: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val selectedEditorMode: PhoneMode = PhoneMode.KIDS,
    val isParentUnlockedInKids: Boolean = false,
    val pendingUnlockTargetMode: PhoneMode? = null,
    val showSetPinDialog: Boolean = false,
    val showAppPickerForMode: PhoneMode? = null,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val feedbackMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GridIronRepository.getInstance(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            gridIron = repository.currentState(),
            isAccessibilityEnabled = checkAccessibilityEnabled(),
            hasNotificationPolicyAccess = SystemEffectsController.hasNotificationPolicyAccess(application),
            hasWriteSecureSettings = SystemEffectsController.hasWriteSecureSettings(application),
            isBiometricAvailable = checkBiometricAvailable(application),
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.state.collect { state ->
                _uiState.update { ui ->
                    ui.copy(
                        gridIron = state,
                        isParentUnlockedInKids = if (state.activeMode == PhoneMode.KIDS) {
                            ui.isParentUnlockedInKids
                        } else {
                            false
                        },
                    )
                }
            }
        }
        loadInstalledApps()
    }

    fun refreshEnvironment() {
        val current = repository.expireHardcoreIfDue()
        SystemEffectsController.syncForState(getApplication(), current)
        _uiState.update {
            it.copy(
                gridIron = current,
                isAccessibilityEnabled = checkAccessibilityEnabled(),
                hasNotificationPolicyAccess = SystemEffectsController.hasNotificationPolicyAccess(getApplication()),
                hasWriteSecureSettings = SystemEffectsController.hasWriteSecureSettings(getApplication()),
                isBiometricAvailable = checkBiometricAvailable(getApplication()),
            )
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectEditorMode(mode: PhoneMode) {
        if (mode == PhoneMode.NORMAL) return
        _uiState.update { it.copy(selectedEditorMode = mode) }
    }

    fun requestModeSwitch(target: PhoneMode) {
        val current = repository.currentState()
        if (target == current.activeMode) return

        if (current.activeMode == PhoneMode.KIDS && !_uiState.value.isParentUnlockedInKids) {
            _uiState.update { it.copy(pendingUnlockTargetMode = target, feedbackMessage = null) }
            return
        }

        when (val result = repository.switchMode(target, biometricVerified = _uiState.value.isParentUnlockedInKids)) {
            ModeSwitchResult.Success -> {
                SystemEffectsController.syncForState(getApplication(), repository.currentState())
                if (target == PhoneMode.KIDS) {
                    _uiState.update { it.copy(isParentUnlockedInKids = false, feedbackMessage = null) }
                }
                requestTileRefresh()
            }
            ModeSwitchResult.PinRequiredToSetUpKids -> {
                _uiState.update {
                    it.copy(
                        showSetPinDialog = true,
                        feedbackMessage = "Set a Parent PIN before starting Kids Mode.",
                    )
                }
            }
            ModeSwitchResult.InvalidPin -> {
                _uiState.update { it.copy(pendingUnlockTargetMode = target, feedbackMessage = null) }
            }
            is ModeSwitchResult.HardcoreLocked -> {
                val until = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(result.endsAtMs))
                _uiState.update { it.copy(feedbackMessage = "Hardcore lock is active until $until.") }
            }
        }
    }

    fun submitUnlockPin(pin: String) {
        val target = _uiState.value.pendingUnlockTargetMode
        if (target != null) {
            when (val result = repository.switchMode(target, pin)) {
                ModeSwitchResult.Success -> {
                    SystemEffectsController.syncForState(getApplication(), repository.currentState())
                    _uiState.update {
                        it.copy(
                            pendingUnlockTargetMode = null,
                            isParentUnlockedInKids = false,
                            feedbackMessage = null,
                        )
                    }
                    requestTileRefresh()
                }
                ModeSwitchResult.InvalidPin -> {
                    _uiState.update { it.copy(feedbackMessage = "Incorrect PIN. Try again.") }
                }
                is ModeSwitchResult.HardcoreLocked -> {
                    val until = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(result.endsAtMs))
                    _uiState.update {
                        it.copy(pendingUnlockTargetMode = null, feedbackMessage = "Hardcore lock is active until $until.")
                    }
                }
                ModeSwitchResult.PinRequiredToSetUpKids -> {
                    _uiState.update { it.copy(pendingUnlockTargetMode = null, showSetPinDialog = true) }
                }
            }
            return
        }

        if (repository.verifyPin(pin)) {
            _uiState.update { it.copy(isParentUnlockedInKids = true, feedbackMessage = null) }
        } else {
            _uiState.update { it.copy(feedbackMessage = "Incorrect PIN. Try again.") }
        }
    }

    fun unlockWithBiometric() {
        val target = _uiState.value.pendingUnlockTargetMode
        if (target != null) {
            when (val result = repository.switchMode(target, biometricVerified = true)) {
                ModeSwitchResult.Success -> {
                    SystemEffectsController.syncForState(getApplication(), repository.currentState())
                    _uiState.update {
                        it.copy(
                            pendingUnlockTargetMode = null,
                            isParentUnlockedInKids = false,
                            feedbackMessage = null,
                        )
                    }
                    requestTileRefresh()
                }
                is ModeSwitchResult.HardcoreLocked -> {
                    val until = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(result.endsAtMs))
                    _uiState.update {
                        it.copy(pendingUnlockTargetMode = null, feedbackMessage = "Hardcore lock is active until $until.")
                    }
                }
                else -> _uiState.update { it.copy(pendingUnlockTargetMode = null) }
            }
            return
        }
        _uiState.update { it.copy(isParentUnlockedInKids = true, feedbackMessage = null) }
    }

    fun showGrayscaleHint() {
        _uiState.update {
            it.copy(
                feedbackMessage = "Run via ADB: adb shell pm grant com.gridiron.app android.permission.WRITE_SECURE_SETTINGS"
            )
        }
    }

    fun dismissUnlockDialog() {
        _uiState.update { it.copy(pendingUnlockTargetMode = null) }
    }

    fun openSetPinDialog() {
        _uiState.update { it.copy(showSetPinDialog = true, feedbackMessage = null) }
    }

    fun dismissSetPinDialog() {
        _uiState.update { it.copy(showSetPinDialog = false) }
    }

    fun savePin(newPin: String, currentPin: String?) {
        val ok = repository.setPin(newPin, currentPin)
        if (ok) {
            _uiState.update { it.copy(showSetPinDialog = false, feedbackMessage = null) }
        } else {
            val msg = if (repository.currentState().hasPin) {
                "Check current PIN and ensure new PIN is 4 to 8 digits."
            } else {
                "PIN must be 4 to 8 digits."
            }
            _uiState.update { it.copy(feedbackMessage = msg) }
        }
    }

    fun openAppPicker(mode: PhoneMode) {
        _uiState.update { it.copy(showAppPickerForMode = mode) }
    }

    fun dismissAppPicker() {
        _uiState.update { it.copy(showAppPickerForMode = null) }
    }

    fun toggleAppInMode(mode: PhoneMode, pkg: String) {
        val unlocked = _uiState.value.isParentUnlockedInKids
        when (mode) {
            PhoneMode.KIDS -> {
                repository.updateKidsRules(pin = null, biometricVerified = unlocked) { rules ->
                    if (rules.appFilterMode == AppFilterMode.BLOCKLIST) {
                        rules.copy(blockedPackages = toggleSet(rules.blockedPackages, pkg))
                    } else {
                        rules.copy(allowedPackages = toggleSet(rules.allowedPackages, pkg))
                    }
                }
            }
            PhoneMode.BUSY -> {
                repository.updateBusyRules { rules ->
                    rules.copy(blockedPackages = toggleSet(rules.blockedPackages, pkg))
                }
            }
            PhoneMode.HARDCORE -> {
                repository.updateHardcoreRules { rules ->
                    rules.copy(blockedPackages = toggleSet(rules.blockedPackages, pkg))
                }
            }
            PhoneMode.NORMAL -> Unit
        }
    }

    fun setKidsFilterMode(filterMode: AppFilterMode) {
        repository.updateKidsRules(pin = null, biometricVerified = _uiState.value.isParentUnlockedInKids) {
            it.copy(appFilterMode = filterMode)
        }
    }

    fun setKidsSessionDuration(minutes: Int) {
        repository.updateKidsRules(pin = null, biometricVerified = _uiState.value.isParentUnlockedInKids) {
            it.copy(sessionDurationMinutes = minutes)
        }
    }

    fun updateYoutubeGuard(
        blockSettings: Boolean? = null,
        blockAccountMenu: Boolean? = null,
        blockShorts: Boolean? = null,
        blockComments: Boolean? = null,
        blockSearch: Boolean? = null,
    ) {
        repository.updateKidsRules(pin = null, biometricVerified = _uiState.value.isParentUnlockedInKids) { rules ->
            val yt = rules.youtubeGuard
            rules.copy(
                youtubeGuard = yt.copy(
                    blockSettings = blockSettings ?: yt.blockSettings,
                    blockAccountMenu = blockAccountMenu ?: yt.blockAccountMenu,
                    blockShorts = blockShorts ?: yt.blockShorts,
                    blockComments = blockComments ?: yt.blockComments,
                    blockSearch = blockSearch ?: yt.blockSearch,
                )
            )
        }
    }

    fun setKidsBlockIncognito(enabled: Boolean) {
        repository.updateKidsRules(pin = null, biometricVerified = _uiState.value.isParentUnlockedInKids) { rules ->
            rules.copy(webGuard = rules.webGuard.copy(blockIncognito = enabled))
        }
    }

    fun applyKidsEssentialsPreset() {
        repository.updateKidsRules(pin = null, biometricVerified = _uiState.value.isParentUnlockedInKids) { rules ->
            rules.copy(
                appFilterMode = AppFilterMode.BLOCKLIST,
                blockedPackages = DEFAULT_KIDS_BLOCKED_PACKAGES,
                youtubeGuard = rules.youtubeGuard.copy(
                    blockSettings = true,
                    blockAccountMenu = true,
                    blockShorts = true,
                ),
                webGuard = rules.webGuard.copy(
                    blockIncognito = true,
                    blockedKeywords = rules.webGuard.blockedKeywords + DEFAULT_KIDS_KEYWORDS,
                ),
            )
        }
        _uiState.update { it.copy(feedbackMessage = "Kids Essentials applied.") }
    }

    fun applySocialPreset(mode: PhoneMode) {
        when (mode) {
            PhoneMode.BUSY -> repository.updateBusyRules {
                it.copy(blockedPackages = it.blockedPackages + DEFAULT_DISTRACTION_PACKAGES)
            }
            PhoneMode.HARDCORE -> repository.updateHardcoreRules {
                it.copy(blockedPackages = it.blockedPackages + DEFAULT_DISTRACTION_PACKAGES)
            }
            else -> Unit
        }
    }

    fun addKeyword(mode: PhoneMode, rawKeyword: String) {
        val cleaned = rawKeyword.trim().lowercase()
        if (cleaned.isEmpty()) return
        val unlocked = _uiState.value.isParentUnlockedInKids
        when (mode) {
            PhoneMode.KIDS -> repository.updateKidsRules(pin = null, biometricVerified = unlocked) { rules ->
                rules.copy(webGuard = rules.webGuard.copy(blockedKeywords = rules.webGuard.blockedKeywords + cleaned))
            }
            PhoneMode.BUSY -> repository.updateBusyRules { rules ->
                rules.copy(blockedKeywords = rules.blockedKeywords + cleaned)
            }
            PhoneMode.HARDCORE -> repository.updateHardcoreRules { rules ->
                rules.copy(blockedKeywords = rules.blockedKeywords + cleaned)
            }
            PhoneMode.NORMAL -> Unit
        }
    }

    fun removeKeyword(mode: PhoneMode, keyword: String) {
        val unlocked = _uiState.value.isParentUnlockedInKids
        when (mode) {
            PhoneMode.KIDS -> repository.updateKidsRules(pin = null, biometricVerified = unlocked) { rules ->
                rules.copy(webGuard = rules.webGuard.copy(blockedKeywords = rules.webGuard.blockedKeywords - keyword))
            }
            PhoneMode.BUSY -> repository.updateBusyRules { rules ->
                rules.copy(blockedKeywords = rules.blockedKeywords - keyword)
            }
            PhoneMode.HARDCORE -> repository.updateHardcoreRules { rules ->
                rules.copy(blockedKeywords = rules.blockedKeywords - keyword)
            }
            PhoneMode.NORMAL -> Unit
        }
    }

    fun setAdultBlockShorts(mode: PhoneMode, enabled: Boolean) {
        when (mode) {
            PhoneMode.BUSY -> repository.updateBusyRules { it.copy(blockShorts = enabled) }
            PhoneMode.HARDCORE -> repository.updateHardcoreRules { it.copy(blockShorts = enabled) }
            else -> Unit
        }
    }

    fun setHardcoreDuration(minutes: Int) {
        repository.updateHardcoreRules { it.copy(lockDurationMinutes = minutes) }
    }

    fun setBusyDnd(enabled: Boolean) {
        repository.updateBusyRules { it.copy(enableDnd = enabled) }
        SystemEffectsController.syncForState(getApplication(), repository.currentState())
    }

    fun setHardcoreDnd(enabled: Boolean) {
        repository.updateHardcoreRules { it.copy(enableDnd = enabled) }
        SystemEffectsController.syncForState(getApplication(), repository.currentState())
    }

    fun setHardcoreGrayscale(enabled: Boolean) {
        repository.updateHardcoreRules { it.copy(enableGrayscale = enabled) }
        SystemEffectsController.syncForState(getApplication(), repository.currentState())
    }

    fun setTheme(themeId: String) {
        repository.setTheme(themeId)
    }

    private fun toggleSet(source: Set<String>, item: String): Set<String> =
        if (item in source) source - item else source + item

    private fun loadInstalledApps() {
        _uiState.update { it.copy(isLoadingApps = true) }
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val pm = app.packageManager
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                resolved
                    .mapNotNull { info ->
                        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                        if (pkg == app.packageName) return@mapNotNull null
                        val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                        InstalledAppInfo(packageName = pkg, label = label)
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.label.lowercase() }
            }
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    private fun checkAccessibilityEnabled(): Boolean {
        val app = getApplication<Application>()
        val enabled = Settings.Secure.getString(
            app.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val expected = ComponentName(app, GridIronAccessibilityService::class.java).flattenToString()
        val shortExpected = "${app.packageName}/.${GridIronAccessibilityService::class.java.simpleName}"
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) || it.equals(shortExpected, ignoreCase = true) }
    }

    private fun checkBiometricAvailable(app: Application): Boolean {
        val bm = BiometricManager.from(app)
        return bm.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun requestTileRefresh() {
        val app = getApplication<Application>()
        TileService.requestListeningState(app, ComponentName(app, GridIronTileService::class.java))
    }
}
