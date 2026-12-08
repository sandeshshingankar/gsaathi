package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InterfaceLanguage
import com.example.data.model.SavedScheme
import com.example.data.model.ThemePreference
import com.example.data.model.UserProfile
import com.example.ui.BackendConnectionState
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalGSaathiSpacing
import com.example.ui.theme.LocalizedUiStrings
import com.example.ui.theme.fontFamilyForText
import kotlinx.coroutines.launch

@Composable
fun ProfileSettingsScreen(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    savedSchemes: List<SavedScheme>,
    isLiveAiEnabled: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (
        fullName: String,
        phoneNumber: String,
        location: String,
        occupation: String,
        annualIncome: String,
        category: String,
    ) -> Unit,
    onSelectInterfaceLanguage: (InterfaceLanguage) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleApplicationUpdates: (Boolean) -> Unit,
    onToggleDeadlineAlerts: (Boolean) -> Unit,
    onClearChatHistory: () -> Unit,
    onAskScheme: (String) -> Unit,
    onRemoveSavedScheme: (Long) -> Unit,
    onResetPreferences: () -> Unit,
    modifier: Modifier = Modifier,
    backendConnectionState: BackendConnectionState = BackendConnectionState.Idle,
    onSaveAndTestBackend: (String) -> Unit = {},
) {
    val extendedColors = LocalGSaathiColors.current
    val spacing = LocalGSaathiSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showPersonalDataDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showResetPrefsDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cdNavigateBack,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = strings.profileSettings,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spacing.formMaxWidth),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Personal Profile Summary Card with visible Edit Profile button (>= 48dp)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_hero_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = userProfile.initials,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = userProfile.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = userProfile.phoneNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                )
                                Text(
                                    text = "${userProfile.location} • ${userProfile.occupation}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extendedColors.secondaryText,
                                )
                            }
                        }

                        Text(
                            text = strings.localProfileCaption,
                            style = MaterialTheme.typography.labelMedium,
                            color = extendedColors.secondaryText,
                        )

                        OutlinedButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("edit_profile_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.editProfileButton)
                        }
                    }
                }

                // App interface language
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.appInterfaceLanguage,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.appInterfaceLanguageHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InterfaceLanguage.entries.forEach { lang ->
                            val selected = userProfile.interfaceLanguage == lang
                            SelectableOptionCard(
                                selected = selected,
                                label = lang.displayLabel,
                                icon = if (selected) Icons.Outlined.CheckCircle else null,
                                onClick = { onSelectInterfaceLanguage(lang) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lang_option_${lang.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Appearance
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.appearance,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.appearanceHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.secondaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreference.entries.forEach { pref ->
                            val selected = userProfile.themePreference == pref
                            val icon = when (pref) {
                                ThemePreference.LIGHT -> Icons.Outlined.LightMode
                                ThemePreference.DARK -> Icons.Outlined.DarkMode
                                ThemePreference.SYSTEM -> Icons.Outlined.Contrast
                            }
                            val label = when (pref) {
                                ThemePreference.LIGHT -> strings.light
                                ThemePreference.DARK -> strings.dark
                                ThemePreference.SYSTEM -> strings.system
                            }
                            SelectableOptionCard(
                                selected = selected,
                                label = label,
                                icon = icon,
                                onClick = { onSelectTheme(pref) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_chip_${pref.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Notifications
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.notifications,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.notificationsHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.secondaryText,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            NotificationToggleRow(
                                title = strings.applicationUpdates,
                                subtitle = strings.applicationUpdatesSub,
                                checked = userProfile.notifyApplicationUpdates,
                                onCheckedChange = onToggleApplicationUpdates,
                                modifier = Modifier.testTag("switch_application_updates"),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            NotificationToggleRow(
                                title = strings.deadlineAlerts,
                                subtitle = strings.deadlineAlertsSub,
                                checked = userProfile.notifyDeadlineAlerts,
                                onCheckedChange = onToggleDeadlineAlerts,
                                modifier = Modifier.testTag("switch_deadline_alerts"),
                            )
                        }
                    }
                }

                // Privacy & Support
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.privacySupport,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SupportNavigationRow(
                                icon = Icons.Outlined.VerifiedUser,
                                title = strings.privacySecurity,
                                subtitle = strings.privacySecuritySub,
                                onClick = { showPrivacyDialog = true },
                                modifier = Modifier.testTag("row_privacy_security"),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SupportNavigationRow(
                                icon = Icons.Outlined.ManageAccounts,
                                title = strings.managePersonalData,
                                subtitle = strings.managePersonalDataSub,
                                onClick = { showPersonalDataDialog = true },
                                modifier = Modifier.testTag("row_manage_personal_data"),
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            SupportNavigationRow(
                                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                title = strings.helpSupport,
                                subtitle = strings.helpSupportSub,
                                onClick = { showHelpDialog = true },
                                modifier = Modifier.testTag("row_help_support"),
                            )
                        }
                    }
                }

                // Backend API endpoint configuration (for emulator 10.0.2.2 or LAN FastAPI host)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    var backendUrlInput by remember(userProfile.backendBaseUrl) {
                        mutableStateOf(userProfile.backendBaseUrl)
                    }
                    Text(
                        text = "Backend Server (FastAPI)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedTextField(
                                value = backendUrlInput,
                                onValueChange = { backendUrlInput = it },
                                label = { Text("Server Base URL") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("backend_url_input"),
                            )
                            val (statusText, statusColor) = when (backendConnectionState) {
                                BackendConnectionState.Idle ->
                                    "Use http://10.0.2.2:8000 on Android emulator or your machine LAN IP." to extendedColors.secondaryText
                                BackendConnectionState.Testing ->
                                    "Checking /ready endpoint…" to MaterialTheme.colorScheme.primary
                                is BackendConnectionState.Connected ->
                                    backendConnectionState.message to extendedColors.success
                                is BackendConnectionState.Degraded ->
                                    backendConnectionState.message to extendedColors.warning
                                is BackendConnectionState.Failed ->
                                    backendConnectionState.message to MaterialTheme.colorScheme.error
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = statusColor,
                            )
                            OutlinedButton(
                                onClick = { onSaveAndTestBackend(backendUrlInput) },
                                enabled = backendConnectionState !is BackendConnectionState.Testing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("test_backend_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Text("Save & Test Connection")
                            }
                        }
                    }
                }

                // Honest "Reset Local Preferences" button (does not imply fake account authentication)
                OutlinedButton(
                    onClick = { showResetPrefsDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("reset_preferences_button"),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.resetPreferencesButton,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            userProfile = userProfile,
            strings = strings,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, loc, occ, inc, cat ->
                onSaveProfile(name, phone, loc, occ, inc, cat)
                showEditProfileDialog = false
                scope.launch { snackbarHostState.showSnackbar(strings.profileUpdatedSnackbar) }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacySecurity) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.privacyDialogLocalNote,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = if (isLiveAiEnabled) strings.aiEngineLiveStatus else strings.aiEnginePreviewStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.secondaryText,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearChatHistory()
                        showPrivacyDialog = false
                        scope.launch { snackbarHostState.showSnackbar(strings.chatHistoryClearedSnackbar) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.clearChatHistory, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.close)
                }
            },
        )
    }

    if (showPersonalDataDialog) {
        AlertDialog(
            onDismissRequest = { showPersonalDataDialog = false },
            title = { Text(strings.managePersonalData) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${strings.occupationLabel}: ${userProfile.occupation}", style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.annualIncomeLabel}: ${userProfile.annualIncome}", style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.categoryLabel}: ${userProfile.category}", style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.savedSchemesCountLabel}: ${savedSchemes.size}", style = MaterialTheme.typography.bodyMedium)
                    if (savedSchemes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        savedSchemes.take(3).forEach { scheme ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        showPersonalDataDialog = false
                                        onAskScheme("Tell me more about ${scheme.name}")
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "• ${scheme.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { onRemoveSavedScheme(scheme.id) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(strings.removeLabel, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPersonalDataDialog = false
                        showEditProfileDialog = true
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.editDetails)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPersonalDataDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.done)
                }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(strings.helpSupport) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.helpHowTitle,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = strings.helpHowBody,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = strings.helpOfficialInfo,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.independentDisclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.secondaryText,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showHelpDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.gotIt)
                }
            },
        )
    }

    if (showResetPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showResetPrefsDialog = false },
            title = { Text(strings.resetPreferencesTitle) },
            text = {
                Text(strings.resetPreferencesBody, style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetPrefsDialog = false
                        onResetPreferences()
                        scope.launch { snackbarHostState.showSnackbar(strings.resetPreferencesSnackbar) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetPrefsDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun SelectableOptionCard(
    selected: Boolean,
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = fontFamilyForText(label),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.secondaryText,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun SupportNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.secondaryText,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = extendedColors.secondaryText,
        )
    }
}

@Composable
private fun EditProfileDialog(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit,
) {
    var fullName by remember { mutableStateOf(userProfile.fullName) }
    var phone by remember { mutableStateOf(userProfile.phoneNumber) }
    var location by remember { mutableStateOf(userProfile.location) }
    var occupation by remember { mutableStateOf(userProfile.occupation) }
    var income by remember { mutableStateOf(userProfile.annualIncome) }
    var category by remember { mutableStateOf(userProfile.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfileDialogTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(strings.fullNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.phoneNumberLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(strings.locationLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text(strings.occupationLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = income,
                    onValueChange = { income = it },
                    label = { Text(strings.annualIncomeLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(strings.categoryLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(fullName, phone, location, occupation, income, category) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(strings.cancel)
            }
        },
    )
}
