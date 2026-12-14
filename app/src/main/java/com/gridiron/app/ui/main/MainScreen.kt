package com.gridiron.app.ui.main

import android.content.Intent
import android.provider.Settings
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gridiron.app.R
import com.gridiron.app.data.AppFilterMode
import com.gridiron.app.data.GridIronState
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.ui.theme.GridIronTheme
import com.gridiron.app.ui.theme.ThemeCatalog
import com.gridiron.app.ui.theme.ThemeStudioDialog
import kotlinx.coroutines.delay

@Composable
fun MainRoute(model: MainViewModel = viewModel()) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleResumeEffect(Unit) {
        model.refreshEnvironment()
        onPauseOrDispose {}
    }

    MainScreen(
        state = state,
        onOpenAccessibilitySettings = {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        },
        onOpenDndSettings = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        },
        onShowGrayscaleHint = model::showGrayscaleHint,
        onSelectTab = model::selectTab,
        onSwitchMode = model::requestModeSwitch,
        onSelectEditorMode = model::selectEditorMode,
        onUnlockWithPin = model::submitUnlockPin,
        onRequestBiometricUnlock = {
            val activity = context as? FragmentActivity ?: return@MainScreen
            showParentBiometricPrompt(
                activity = activity,
                onSuccess = model::unlockWithBiometric,
            )
        },
        onDismissUnlock = model::dismissUnlockDialog,
        onOpenSetPin = model::openSetPinDialog,
        onDismissSetPin = model::dismissSetPinDialog,
        onSavePin = model::savePin,
        onOpenAppPicker = model::openAppPicker,
        onDismissAppPicker = model::dismissAppPicker,
        onToggleApp = model::toggleAppInMode,
        onSetKidsFilterMode = model::setKidsFilterMode,
        onSetKidsTimer = model::setKidsSessionDuration,
        onUpdateYoutubeGuard = model::updateYoutubeGuard,
        onSetKidsIncognito = model::setKidsBlockIncognito,
        onApplyKidsPreset = model::applyKidsEssentialsPreset,
        onApplySocialPreset = model::applySocialPreset,
        onAddKeyword = model::addKeyword,
        onRemoveKeyword = model::removeKeyword,
        onSetAdultBlockShorts = model::setAdultBlockShorts,
        onSetHardcoreDuration = model::setHardcoreDuration,
        onSetBusyDnd = model::setBusyDnd,
        onSetHardcoreDnd = model::setHardcoreDnd,
        onSetHardcoreGrayscale = model::setHardcoreGrayscale,
        onSelectTheme = model::setTheme,
        onClearFeedback = model::clearFeedback,
    )
}

private fun showParentBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
        },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(activity.getString(R.string.biometric_prompt_title))
        .setSubtitle(activity.getString(R.string.biometric_prompt_subtitle))
        .setNegativeButtonText(activity.getString(R.string.biometric_prompt_cancel))
        .build()
    prompt.authenticate(info)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    state: MainUiState,
    onOpenAccessibilitySettings: () -> Unit = {},
    onOpenDndSettings: () -> Unit = {},
    onShowGrayscaleHint: () -> Unit = {},
    onSelectTab: (MainTab) -> Unit = {},
    onSwitchMode: (PhoneMode) -> Unit = {},
    onSelectEditorMode: (PhoneMode) -> Unit = {},
    onUnlockWithPin: (String) -> Unit = {},
    onRequestBiometricUnlock: () -> Unit = {},
    onDismissUnlock: () -> Unit = {},
    onOpenSetPin: () -> Unit = {},
    onDismissSetPin: () -> Unit = {},
    onSavePin: (String, String?) -> Unit = { _, _ -> },
    onOpenAppPicker: (PhoneMode) -> Unit = {},
    onDismissAppPicker: () -> Unit = {},
    onToggleApp: (PhoneMode, String) -> Unit = { _, _ -> },
    onSetKidsFilterMode: (AppFilterMode) -> Unit = {},
    onSetKidsTimer: (Int) -> Unit = {},
    onUpdateYoutubeGuard: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit = { _, _, _, _, _ -> },
    onSetKidsIncognito: (Boolean) -> Unit = {},
    onApplyKidsPreset: () -> Unit = {},
    onApplySocialPreset: (PhoneMode) -> Unit = {},
    onAddKeyword: (PhoneMode, String) -> Unit = { _, _ -> },
    onRemoveKeyword: (PhoneMode, String) -> Unit = { _, _ -> },
    onSetAdultBlockShorts: (PhoneMode, Boolean) -> Unit = { _, _ -> },
    onSetHardcoreDuration: (Int) -> Unit = {},
    onSetBusyDnd: (Boolean) -> Unit = {},
    onSetHardcoreDnd: (Boolean) -> Unit = {},
    onSetHardcoreGrayscale: (Boolean) -> Unit = {},
    onSelectTheme: (String) -> Unit = {},
    onClearFeedback: () -> Unit = {},
) {
    val gridIron = state.gridIron
    val lockedByKids = gridIron.activeMode == PhoneMode.KIDS && !state.isParentUnlockedInKids
    var showThemeStudio by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.primary,
                    ),
                    windowInsets = WindowInsets.statusBars,
                    actions = {
                        if (!lockedByKids) {
                            TextButton(onClick = onOpenSetPin) {
                                Text(
                                    stringResource(
                                        if (gridIron.hasPin) R.string.change_parent_pin else R.string.set_parent_pin
                                    )
                                )
                            }
                        }
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        bottomBar = {
            if (!lockedByKids) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.MODES,
                            onClick = { onSelectTab(MainTab.MODES) },
                            icon = { Icon(painterResource(R.drawable.ic_nav_modes), contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_modes)) },
                            colors = navColors,
                        )
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.RULES,
                            onClick = { onSelectTab(MainTab.RULES) },
                            icon = { Icon(painterResource(R.drawable.ic_nav_rules), contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_rules)) },
                            colors = navColors,
                        )
                        NavigationBarItem(
                            selected = state.selectedTab == MainTab.SETTINGS,
                            onClick = { onSelectTab(MainTab.SETTINGS) },
                            icon = { Icon(painterResource(R.drawable.ic_nav_settings), contentDescription = null) },
                            label = { Text(stringResource(R.string.tab_settings)) },
                            colors = navColors,
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.feedbackMessage != null) {
                item {
                    FeedbackBanner(message = state.feedbackMessage, onDismiss = onClearFeedback)
                }
            }

            if (lockedByKids) {
                item {
                    ActiveModeBanner(
                        gridIron = gridIron,
                        onSwitchToNormal = { onSwitchMode(PhoneMode.NORMAL) },
                    )
                }
                item {
                    KidsPinGateCard(
                        isBiometricAvailable = state.isBiometricAvailable,
                        onUnlock = onUnlockWithPin,
                        onBiometricUnlock = onRequestBiometricUnlock,
                    )
                }
            } else {
                when (state.selectedTab) {
                    MainTab.MODES -> {
                        item {
                            ActiveModeBanner(
                                gridIron = gridIron,
                                onSwitchToNormal = { onSwitchMode(PhoneMode.NORMAL) },
                            )
                        }
                        item {
                            PermissionHealthRow(
                                guardOn = state.isAccessibilityEnabled,
                                dndOn = state.hasNotificationPolicyAccess,
                                grayscaleOn = state.hasWriteSecureSettings,
                                onGuardClick = onOpenAccessibilitySettings,
                                onDndClick = onOpenDndSettings,
                                onGrayscaleClick = onShowGrayscaleHint,
                            )
                        }
                        item {
                            ModeSwitcherSection(
                                gridIron = gridIron,
                                onSelectMode = onSwitchMode,
                            )
                        }
                    }

                    MainTab.RULES -> {
                        item {
                            Text(
                                text = stringResource(R.string.configure_rules_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(PhoneMode.KIDS, PhoneMode.BUSY, PhoneMode.HARDCORE).forEach { mode ->
                                    FilterChip(
                                        selected = state.selectedEditorMode == mode,
                                        onClick = { onSelectEditorMode(mode) },
                                        label = { Text(modeLabel(mode)) },
                                    )
                                }
                            }
                        }
                        item {
                            when (state.selectedEditorMode) {
                                PhoneMode.KIDS -> KidsRuleEditor(
                                    gridIron = gridIron,
                                    onOpenAppPicker = { onOpenAppPicker(PhoneMode.KIDS) },
                                    onSetFilterMode = onSetKidsFilterMode,
                                    onSetTimer = onSetKidsTimer,
                                    onUpdateYoutubeGuard = onUpdateYoutubeGuard,
                                    onSetIncognito = onSetKidsIncognito,
                                    onAddKeyword = { onAddKeyword(PhoneMode.KIDS, it) },
                                    onRemoveKeyword = { onRemoveKeyword(PhoneMode.KIDS, it) },
                                    onApplyPreset = onApplyKidsPreset,
                                )
                                PhoneMode.BUSY -> AdultRuleEditor(
                                    mode = PhoneMode.BUSY,
                                    blockedCount = gridIron.busyRules.blockedPackages.size,
                                    blockShorts = gridIron.busyRules.blockShorts,
                                    keywords = gridIron.busyRules.blockedKeywords,
                                    lockDurationMinutes = null,
                                    enableDnd = gridIron.busyRules.enableDnd,
                                    enableGrayscale = null,
                                    hasDndAccess = state.hasNotificationPolicyAccess,
                                    hasSecureSettings = state.hasWriteSecureSettings,
                                    onOpenAppPicker = { onOpenAppPicker(PhoneMode.BUSY) },
                                    onSetBlockShorts = { onSetAdultBlockShorts(PhoneMode.BUSY, it) },
                                    onAddKeyword = { onAddKeyword(PhoneMode.BUSY, it) },
                                    onRemoveKeyword = { onRemoveKeyword(PhoneMode.BUSY, it) },
                                    onSetDuration = {},
                                    onSetDnd = onSetBusyDnd,
                                    onSetGrayscale = {},
                                    onOpenDndSettings = onOpenDndSettings,
                                    onApplySocialPreset = { onApplySocialPreset(PhoneMode.BUSY) },
                                )
                                PhoneMode.HARDCORE -> AdultRuleEditor(
                                    mode = PhoneMode.HARDCORE,
                                    blockedCount = gridIron.hardcoreRules.blockedPackages.size,
                                    blockShorts = gridIron.hardcoreRules.blockShorts,
                                    keywords = gridIron.hardcoreRules.blockedKeywords,
                                    lockDurationMinutes = gridIron.hardcoreRules.lockDurationMinutes,
                                    enableDnd = gridIron.hardcoreRules.enableDnd,
                                    enableGrayscale = gridIron.hardcoreRules.enableGrayscale,
                                    hasDndAccess = state.hasNotificationPolicyAccess,
                                    hasSecureSettings = state.hasWriteSecureSettings,
                                    onOpenAppPicker = { onOpenAppPicker(PhoneMode.HARDCORE) },
                                    onSetBlockShorts = { onSetAdultBlockShorts(PhoneMode.HARDCORE, it) },
                                    onAddKeyword = { onAddKeyword(PhoneMode.HARDCORE, it) },
                                    onRemoveKeyword = { onRemoveKeyword(PhoneMode.HARDCORE, it) },
                                    onSetDuration = onSetHardcoreDuration,
                                    onSetDnd = onSetHardcoreDnd,
                                    onSetGrayscale = onSetHardcoreGrayscale,
                                    onOpenDndSettings = onOpenDndSettings,
                                    onApplySocialPreset = { onApplySocialPreset(PhoneMode.HARDCORE) },
                                )
                                PhoneMode.NORMAL -> Unit
                            }
                        }
                    }

                    MainTab.SETTINGS -> {
                        item {
                            SettingsTabSection(
                                state = state,
                                onOpenSetPin = onOpenSetPin,
                                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                                onOpenDndSettings = onOpenDndSettings,
                                onShowGrayscaleHint = onShowGrayscaleHint,
                                onOpenThemeStudio = { showThemeStudio = true },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (state.pendingUnlockTargetMode != null) {
        PinPromptDialog(
            title = stringResource(R.string.parent_pin_required),
            isBiometricAvailable = state.isBiometricAvailable,
            onConfirm = onUnlockWithPin,
            onBiometricUnlock = onRequestBiometricUnlock,
            onDismiss = onDismissUnlock,
        )
    }

    if (state.showSetPinDialog) {
        SetPinDialog(
            hasExistingPin = gridIron.hasPin,
            onSave = onSavePin,
            onDismiss = onDismissSetPin,
        )
    }

    val pickerMode = state.showAppPickerForMode
    if (pickerMode != null) {
        val selected = when (pickerMode) {
            PhoneMode.KIDS -> if (gridIron.kidsRules.appFilterMode == AppFilterMode.BLOCKLIST) {
                gridIron.kidsRules.blockedPackages
            } else {
                gridIron.kidsRules.allowedPackages
            }
            PhoneMode.BUSY -> gridIron.busyRules.blockedPackages
            PhoneMode.HARDCORE -> gridIron.hardcoreRules.blockedPackages
            PhoneMode.NORMAL -> emptySet()
        }
        AppPickerDialog(
            apps = state.installedApps,
            isLoading = state.isLoadingApps,
            selectedPackages = selected,
            onToggle = { pkg -> onToggleApp(pickerMode, pkg) },
            onDismiss = onDismissAppPicker,
        )
    }

    if (showThemeStudio) {
        ThemeStudioDialog(
            currentThemeId = gridIron.appThemeId,
            onSelectTheme = onSelectTheme,
            onDismiss = { showThemeStudio = false },
        )
    }
}

@Composable
private fun SettingsTabSection(
    state: MainUiState,
    onOpenSetPin: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onShowGrayscaleHint: () -> Unit,
    onOpenThemeStudio: () -> Unit,
) {
    val activeThemeName = if (state.gridIron.appThemeId == ThemeCatalog.SYSTEM) {
        "System Default"
    } else {
        ThemeCatalog.all.firstOrNull { it.id == state.gridIron.appThemeId }?.name ?: "GridIron Orange"
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Active: $activeThemeName (${ThemeCatalog.all.size} styles)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onOpenThemeStudio, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Theme Studio")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Parent Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (state.gridIron.hasPin) "Parent PIN is configured." else "No Parent PIN set yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (state.isBiometricAvailable) "Fingerprint unlock is available." else "Fingerprint unlock unavailable on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onOpenSetPin, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(if (state.gridIron.hasPin) R.string.change_parent_pin else R.string.set_parent_pin))
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Permissions & System", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = onOpenAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.isAccessibilityEnabled) "GridIron Guard: Enabled" else "Enable GridIron Guard")
                }
                OutlinedButton(onClick = onOpenDndSettings, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.hasNotificationPolicyAccess) "Do Not Disturb Access: Granted" else "Grant Do Not Disturb Access")
                }
                OutlinedButton(onClick = onShowGrayscaleHint, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.hasWriteSecureSettings) "Grayscale Permission: Granted" else "Grayscale Setup (ADB)")
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Offline Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "GridIron has no INTERNET permission, no accounts, and stores all rules locally on this phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActiveModeBanner(
    gridIron: GridIronState,
    onSwitchToNormal: () -> Unit,
) {
    val endsAt = when (gridIron.activeMode) {
        PhoneMode.KIDS -> gridIron.kidsSessionEndsAtMs
        PhoneMode.HARDCORE -> gridIron.hardcoreLockEndsAtMs
        else -> null
    }
    var nowMs by remember(endsAt) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endsAt) {
        if (endsAt != null) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }

    val containerColor = when (gridIron.activeMode) {
        PhoneMode.NORMAL -> MaterialTheme.colorScheme.surfaceVariant
        PhoneMode.BUSY -> MaterialTheme.colorScheme.secondaryContainer
        PhoneMode.HARDCORE -> MaterialTheme.colorScheme.errorContainer
        PhoneMode.KIDS -> MaterialTheme.colorScheme.primaryContainer
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Active: ${modeLabel(gridIron.activeMode)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                val subtitle = if (endsAt != null) {
                    val remainingSec = ((endsAt - nowMs) / 1_000L).coerceAtLeast(0L)
                    if (remainingSec == 0L) "Timer ended" else "Time left: ${formatCountdown(remainingSec)}"
                } else {
                    modeSummary(gridIron, gridIron.activeMode)
                }
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
            }
            if (gridIron.activeMode != PhoneMode.NORMAL) {
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onSwitchToNormal) {
                    Text(stringResource(R.string.switch_to_normal))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PermissionHealthRow(
    guardOn: Boolean,
    dndOn: Boolean,
    grayscaleOn: Boolean,
    onGuardClick: () -> Unit,
    onDndClick: () -> Unit,
    onGrayscaleClick: () -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusChip(label = stringResource(R.string.perm_guard), enabled = guardOn, onClick = onGuardClick)
        StatusChip(label = stringResource(R.string.perm_dnd), enabled = dndOn, onClick = onDndClick)
        StatusChip(label = stringResource(R.string.perm_grayscale), enabled = grayscaleOn, onClick = onGrayscaleClick)
    }
}

@Composable
private fun StatusChip(label: String, enabled: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(if (enabled) "$label ✓" else "$label: Off") },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (enabled) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        ),
    )
}

private fun formatCountdown(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}

@Composable
private fun FeedbackBanner(message: String, onDismiss: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.done))
            }
        }
    }
}

@Composable
private fun KidsPinGateCard(
    isBiometricAvailable: Boolean,
    onUnlock: (String) -> Unit,
    onBiometricUnlock: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.parent_pin_required),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.kids_locked_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pin = it },
                label = { Text(stringResource(R.string.pin_hint)) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onUnlock(pin) },
                enabled = pin.length >= 4,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.unlock))
            }
            if (isBiometricAvailable) {
                OutlinedButton(
                    onClick = onBiometricUnlock,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.unlock_with_fingerprint))
                }
            }
        }
    }
}

@Composable
private fun ModeSwitcherSection(
    gridIron: GridIronState,
    onSelectMode: (PhoneMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PhoneMode.entries.forEach { mode ->
            val selected = mode == gridIron.activeMode
            Card(
                onClick = { onSelectMode(mode) },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = modeLabel(mode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = modeSummary(gridIron, mode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selected) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KidsRuleEditor(
    gridIron: GridIronState,
    onOpenAppPicker: () -> Unit,
    onSetFilterMode: (AppFilterMode) -> Unit,
    onSetTimer: (Int) -> Unit,
    onUpdateYoutubeGuard: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit,
    onSetIncognito: (Boolean) -> Unit,
    onAddKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onApplyPreset: () -> Unit,
) {
    val rules = gridIron.kidsRules
    val selectedAppCount = if (rules.appFilterMode == AppFilterMode.BLOCKLIST) {
        rules.blockedPackages.size
    } else {
        rules.allowedPackages.size
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AssistChip(
            onClick = onApplyPreset,
            label = { Text(stringResource(R.string.preset_kids_essentials)) },
        )
        Text(stringResource(R.string.app_control), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = rules.appFilterMode == AppFilterMode.BLOCKLIST,
                onClick = { onSetFilterMode(AppFilterMode.BLOCKLIST) },
                label = { Text(stringResource(R.string.blocklist_mode)) },
            )
            FilterChip(
                selected = rules.appFilterMode == AppFilterMode.ALLOWLIST,
                onClick = { onSetFilterMode(AppFilterMode.ALLOWLIST) },
                label = { Text(stringResource(R.string.allowlist_mode)) },
            )
        }
        OutlinedButton(onClick = onOpenAppPicker, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.select_apps, selectedAppCount))
        }

        Text(stringResource(R.string.session_timer_label), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0, 15, 30, 60, 120).forEach { mins ->
                FilterChip(
                    selected = rules.sessionDurationMinutes == mins,
                    onClick = { onSetTimer(mins) },
                    label = {
                        Text(
                            if (mins == 0) stringResource(R.string.timer_unlimited)
                            else stringResource(R.string.timer_minutes, mins)
                        )
                    },
                )
            }
        }

        Text(stringResource(R.string.content_control), style = MaterialTheme.typography.titleSmall)
        ToggleRow(stringResource(R.string.yt_block_settings), rules.youtubeGuard.blockSettings) {
            onUpdateYoutubeGuard(it, null, null, null, null)
        }
        ToggleRow(stringResource(R.string.yt_block_account), rules.youtubeGuard.blockAccountMenu) {
            onUpdateYoutubeGuard(null, it, null, null, null)
        }
        ToggleRow(stringResource(R.string.yt_block_shorts), rules.youtubeGuard.blockShorts) {
            onUpdateYoutubeGuard(null, null, it, null, null)
        }
        ToggleRow(stringResource(R.string.yt_block_comments), rules.youtubeGuard.blockComments) {
            onUpdateYoutubeGuard(null, null, null, it, null)
        }
        ToggleRow(stringResource(R.string.yt_block_search), rules.youtubeGuard.blockSearch) {
            onUpdateYoutubeGuard(null, null, null, null, it)
        }
        ToggleRow(stringResource(R.string.web_block_incognito), rules.webGuard.blockIncognito, onSetIncognito)

        KeywordEditor(
            keywords = rules.webGuard.blockedKeywords,
            onAdd = onAddKeyword,
            onRemove = onRemoveKeyword,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdultRuleEditor(
    mode: PhoneMode,
    blockedCount: Int,
    blockShorts: Boolean,
    keywords: Set<String>,
    lockDurationMinutes: Int?,
    enableDnd: Boolean,
    enableGrayscale: Boolean?,
    hasDndAccess: Boolean,
    hasSecureSettings: Boolean,
    onOpenAppPicker: () -> Unit,
    onSetBlockShorts: (Boolean) -> Unit,
    onAddKeyword: (String) -> Unit,
    onRemoveKeyword: (String) -> Unit,
    onSetDuration: (Int) -> Unit,
    onSetDnd: (Boolean) -> Unit,
    onSetGrayscale: (Boolean) -> Unit,
    onOpenDndSettings: () -> Unit,
    onApplySocialPreset: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AssistChip(
            onClick = onApplySocialPreset,
            label = { Text(stringResource(R.string.preset_add_social)) },
        )
        Text(stringResource(R.string.app_control), style = MaterialTheme.typography.titleSmall)
        OutlinedButton(onClick = onOpenAppPicker, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.select_apps, blockedCount))
        }
        if (lockDurationMinutes != null && mode == PhoneMode.HARDCORE) {
            Text(stringResource(R.string.session_timer_label), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 60, 120).forEach { mins ->
                    FilterChip(
                        selected = lockDurationMinutes == mins,
                        onClick = { onSetDuration(mins) },
                        label = { Text(stringResource(R.string.timer_minutes, mins)) },
                    )
                }
            }
        }
        Text(stringResource(R.string.content_control), style = MaterialTheme.typography.titleSmall)
        ToggleRow(stringResource(R.string.yt_block_shorts), blockShorts, onSetBlockShorts)
        ToggleRow(stringResource(R.string.enable_dnd), enableDnd, onSetDnd)
        if (enableDnd && !hasDndAccess) {
            OutlinedButton(onClick = onOpenDndSettings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.grant_dnd_access))
            }
        }
        if (enableGrayscale != null) {
            ToggleRow(stringResource(R.string.enable_grayscale), enableGrayscale, onSetGrayscale)
            if (enableGrayscale && !hasSecureSettings) {
                Text(
                    text = stringResource(R.string.grayscale_adb_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        KeywordEditor(keywords = keywords, onAdd = onAddKeyword, onRemove = onRemoveKeyword)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeywordEditor(
    keywords: Set<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.blocked_keywords_label), style = MaterialTheme.typography.bodyMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.add_keyword_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    onAdd(draft)
                    draft = ""
                },
                enabled = draft.isNotBlank(),
            ) {
                Text(stringResource(R.string.add))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            keywords.sorted().forEach { keyword ->
                InputChip(
                    selected = false,
                    onClick = { onRemove(keyword) },
                    label = { Text("$keyword ×") },
                )
            }
        }
    }
}

@Composable
private fun PinPromptDialog(
    title: String,
    isBiometricAvailable: Boolean,
    onConfirm: (String) -> Unit,
    onBiometricUnlock: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pin = it },
                    label = { Text(stringResource(R.string.pin_hint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                if (isBiometricAvailable) {
                    TextButton(onClick = onBiometricUnlock) {
                        Text(stringResource(R.string.unlock_with_fingerprint))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(pin) }, enabled = pin.length >= 4) {
                Text(stringResource(R.string.unlock))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun SetPinDialog(
    hasExistingPin: Boolean,
    onSave: (String, String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (hasExistingPin) R.string.change_parent_pin else R.string.set_parent_pin))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasExistingPin) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) currentPin = it },
                        label = { Text("Current PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) newPin = it },
                    label = { Text(stringResource(R.string.pin_hint)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(newPin, currentPin.takeIf { hasExistingPin }) },
                enabled = newPin.length in 4..8 && (!hasExistingPin || currentPin.length in 4..8),
            ) {
                Text(stringResource(R.string.save_pin))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun AppPickerDialog(
    apps: List<InstalledAppInfo>,
    isLoading: Boolean,
    selectedPackages: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_control)) },
        text = {
            Column(modifier = Modifier.height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_apps)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                when {
                    isLoading -> Text(stringResource(R.string.loading_apps))
                    filtered.isEmpty() -> Text(stringResource(R.string.no_apps_found))
                    else -> LazyColumn {
                        items(filtered, key = { it.packageName }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = app.packageName in selectedPackages,
                                    onCheckedChange = { onToggle(app.packageName) },
                                )
                                Column {
                                    Text(app.label, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(stringResource(R.string.done)) }
        },
    )
}

@Composable
private fun modeLabel(mode: PhoneMode): String = when (mode) {
    PhoneMode.NORMAL -> stringResource(R.string.mode_normal)
    PhoneMode.BUSY -> stringResource(R.string.mode_busy)
    PhoneMode.HARDCORE -> stringResource(R.string.mode_hardcore)
    PhoneMode.KIDS -> stringResource(R.string.mode_kids)
}

private fun modeSummary(gridIron: GridIronState, mode: PhoneMode): String = when (mode) {
    PhoneMode.NORMAL -> "All blockers, DND, and grayscale off"
    PhoneMode.BUSY -> buildList {
        add("${gridIron.busyRules.blockedPackages.size} apps")
        if (gridIron.busyRules.blockShorts) add("Shorts blocked")
        if (gridIron.busyRules.enableDnd) add("DND")
    }.joinToString(" • ")
    PhoneMode.HARDCORE -> buildList {
        add("${gridIron.hardcoreRules.blockedPackages.size} apps")
        if (gridIron.hardcoreRules.enableGrayscale) add("Grayscale")
        if (gridIron.hardcoreRules.enableDnd) add("DND")
        add("${gridIron.hardcoreRules.lockDurationMinutes}m lock")
    }.joinToString(" • ")
    PhoneMode.KIDS -> buildList {
        val count = if (gridIron.kidsRules.appFilterMode == AppFilterMode.BLOCKLIST) {
            "${gridIron.kidsRules.blockedPackages.size} blocked"
        } else {
            "${gridIron.kidsRules.allowedPackages.size} allowed"
        }
        add(count)
        if (gridIron.kidsRules.youtubeGuard.blockSettings) add("YT Settings")
        if (gridIron.kidsRules.youtubeGuard.blockShorts) add("Shorts")
        add("PIN locked")
    }.joinToString(" • ")
}

@Preview
@Composable
private fun MainScreenPreview() = GridIronTheme(darkTheme = true) {
    MainScreen(
        state = MainUiState(
            gridIron = GridIronState(activeMode = PhoneMode.NORMAL, hasPin = true),
            isAccessibilityEnabled = true,
        )
    )
}
