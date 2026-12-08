package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AttachmentItem
import com.example.data.model.ThemePreference
import com.example.ui.AiChatUiState
import com.example.ui.GSaathiViewModel
import com.example.ui.components.AttachmentPickerSheet
import com.example.ui.components.GSaathiDrawerContent
import com.example.ui.screens.ActiveConversationScreen
import com.example.ui.screens.DiscoverSchemesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyApplicationsScreen
import com.example.ui.screens.MyDocumentsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.GSaathiTheme
import com.example.ui.theme.localizedStringsFor
import kotlinx.coroutines.launch

object GSaathiRoutes {
    const val HOME = "home"
    const val CONVERSATION = "conversation"
    const val PROFILE = "profile"
    const val DISCOVER = "discover"
    const val DOCUMENTS = "documents"
    const val APPLICATIONS = "applications"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GSaathiApp()
        }
    }
}

@Composable
fun GSaathiApp(viewModel: GSaathiViewModel = viewModel()) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val drawerSearchQuery by viewModel.drawerSearchQuery.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val savedSchemes by viewModel.savedSchemes.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val activeConversation by viewModel.activeConversation.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val composerText by viewModel.composerText.collectAsStateWithLifecycle()
    val pendingAttachment by viewModel.pendingAttachment.collectAsStateWithLifecycle()
    val streamState by viewModel.streamState.collectAsStateWithLifecycle()
    val backendConnectionState by viewModel.backendConnectionState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    val strings = remember(userProfile.interfaceLanguage) {
        localizedStringsFor(userProfile.interfaceLanguage)
    }

    val isDarkTheme = when (userProfile.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val context = LocalContext.current
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showAttachmentSheet by remember { mutableStateOf(false) }
    var attachmentIsForDocumentsVault by remember { mutableStateOf(false) }
    var showVoiceFallbackDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val name = resolveDisplayName(context, uri, "document_photo.jpg")
            if (attachmentIsForDocumentsVault) {
                viewModel.addDocument(name, "Uploaded • Photo", uri.toString())
            } else {
                viewModel.attachDocument(
                    AttachmentItem(
                        uriString = uri.toString(),
                        displayName = name,
                        isImage = true,
                    )
                )
            }
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = resolveDisplayName(context, uri, "document.pdf")
            if (attachmentIsForDocumentsVault) {
                viewModel.addDocument(name, "Uploaded • Document", uri.toString())
            } else {
                viewModel.attachDocument(
                    AttachmentItem(
                        uriString = uri.toString(),
                        displayName = name,
                        isImage = false,
                    )
                )
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                viewModel.onComposerTextChanged(spoken)
            }
        }
    }

    val launchVoiceInput: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, userProfile.preferredReplyLanguage.localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, strings.voicePromptText)
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            speechLauncher.launch(intent)
        } else {
            showVoiceFallbackDialog = true
        }
    }

    val sendAndOpenConversation: (String?) -> Unit = { explicitPrompt ->
        viewModel.sendPrompt(explicitPrompt) {
            if (navController.currentDestination?.route != GSaathiRoutes.CONVERSATION) {
                navController.navigate(GSaathiRoutes.CONVERSATION) {
                    launchSingleTop = true
                }
            }
        }
    }

    val isGenerating = streamState is AiChatUiState.Loading || streamState is AiChatUiState.Streaming

    GSaathiTheme(
        darkTheme = isDarkTheme,
        interfaceLanguage = userProfile.interfaceLanguage,
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute == GSaathiRoutes.HOME || currentRoute == GSaathiRoutes.CONVERSATION,
            drawerContent = {
                GSaathiDrawerContent(
                    userProfile = userProfile,
                    strings = strings,
                    currentRoute = currentRoute,
                    searchQuery = drawerSearchQuery,
                    conversations = conversations,
                    documentCount = documents.size,
                    applicationCount = applications.size,
                    activeConversationId = activeConversationId,
                    onCloseDrawer = { scope.launch { drawerState.close() } },
                    onSearchQueryChange = viewModel::onDrawerSearchChanged,
                    onNewChat = {
                        viewModel.startNewChat()
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.HOME) {
                            popUpTo(GSaathiRoutes.HOME) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenDiscoverSchemes = {
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.DISCOVER) { launchSingleTop = true }
                    },
                    onOpenMyDocuments = {
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.DOCUMENTS) { launchSingleTop = true }
                    },
                    onOpenMyApplications = {
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.APPLICATIONS) { launchSingleTop = true }
                    },
                    onSelectConversation = { id ->
                        viewModel.openConversation(id)
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.CONVERSATION) {
                            launchSingleTop = true
                        }
                    },
                    onRenameConversation = viewModel::renameConversation,
                    onDeleteConversation = viewModel::deleteConversation,
                    onOpenProfile = {
                        scope.launch { drawerState.close() }
                        navController.navigate(GSaathiRoutes.PROFILE) {
                            launchSingleTop = true
                        }
                    },
                )
            },
        ) {
            NavHost(
                navController = navController,
                startDestination = GSaathiRoutes.HOME,
                enterTransition = {
                    fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                        animationSpec = tween(240),
                        initialOffsetX = { fullWidth -> fullWidth / 10 },
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(180))
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(200))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                        animationSpec = tween(220),
                        targetOffsetX = { fullWidth -> fullWidth / 10 },
                    )
                },
            ) {
                composable(GSaathiRoutes.HOME) {
                    HomeScreen(
                        userProfile = userProfile,
                        strings = strings,
                        isOnline = isOnline,
                        composerText = composerText,
                        pendingAttachment = pendingAttachment,
                        isGenerating = isGenerating,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNewChat = { viewModel.startNewChat() },
                        onOpenProfile = {
                            navController.navigate(GSaathiRoutes.PROFILE) { launchSingleTop = true }
                        },
                        onSuggestionClick = { prompt -> sendAndOpenConversation(prompt) },
                        onComposerTextChange = viewModel::onComposerTextChanged,
                        onClearAttachment = viewModel::clearAttachment,
                        onAttachClick = {
                            attachmentIsForDocumentsVault = false
                            showAttachmentSheet = true
                        },
                        onVoiceClick = launchVoiceInput,
                        onSendClick = { sendAndOpenConversation(null) },
                    )
                }

                composable(GSaathiRoutes.CONVERSATION) {
                    ActiveConversationScreen(
                        conversation = activeConversation,
                        messages = activeMessages,
                        savedSchemes = savedSchemes,
                        userProfile = userProfile,
                        strings = strings,
                        isOnline = isOnline,
                        streamState = streamState,
                        isLiveAiEnabled = viewModel.isLiveAiEnabled,
                        composerText = composerText,
                        pendingAttachment = pendingAttachment,
                        onBack = {
                            viewModel.startNewChat()
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                        },
                        onNewChat = {
                            viewModel.startNewChat()
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                        },
                        onOpenProfile = {
                            navController.navigate(GSaathiRoutes.PROFILE) { launchSingleTop = true }
                        },
                        onComposerTextChange = viewModel::onComposerTextChanged,
                        onClearAttachment = viewModel::clearAttachment,
                        onAttachClick = {
                            attachmentIsForDocumentsVault = false
                            showAttachmentSheet = true
                        },
                        onVoiceClick = launchVoiceInput,
                        onSendClick = { sendAndOpenConversation(null) },
                        onFollowUpClick = { followUp -> sendAndOpenConversation(followUp) },
                        onToggleSaveScheme = { name, summary ->
                            viewModel.toggleSaveScheme(
                                name = name,
                                summary = summary,
                                category = activeConversation?.categoryTag ?: "Scheme",
                            )
                        },
                        onRetryClick = viewModel::retryLastPrompt,
                        onDismissError = viewModel::dismissError,
                    )
                }

                composable(GSaathiRoutes.PROFILE) {
                    ProfileSettingsScreen(
                        userProfile = userProfile,
                        strings = strings,
                        savedSchemes = savedSchemes,
                        isLiveAiEnabled = viewModel.isLiveAiEnabled,
                        onBack = { navController.popBackStack() },
                        onSaveProfile = viewModel::updateProfile,
                        onSelectInterfaceLanguage = viewModel::setInterfaceLanguage,
                        onSelectTheme = viewModel::setTheme,
                        onToggleApplicationUpdates = viewModel::setNotifyApplicationUpdates,
                        onToggleDeadlineAlerts = viewModel::setNotifyDeadlineAlerts,
                        onClearChatHistory = viewModel::clearAllConversations,
                        onAskScheme = { prompt ->
                            viewModel.startNewChat()
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                            sendAndOpenConversation(prompt)
                        },
                        onRemoveSavedScheme = viewModel::removeSavedScheme,
                        onResetPreferences = viewModel::resetDisplayPreferences,
                        backendConnectionState = backendConnectionState,
                        onSaveAndTestBackend = viewModel::saveAndTestBackendUrl,
                    )
                }

                composable(GSaathiRoutes.DISCOVER) {
                    DiscoverSchemesScreen(
                        schemes = viewModel.discoverSchemes,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onAskAboutScheme = { scheme ->
                            viewModel.startNewChat()
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                            sendAndOpenConversation("Check eligibility and documents for ${scheme.name}")
                        },
                        onStartApplication = viewModel::startApplication,
                    )
                }

                composable(GSaathiRoutes.DOCUMENTS) {
                    MyDocumentsScreen(
                        documents = documents,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onUploadDocumentClick = {
                            attachmentIsForDocumentsVault = true
                            showAttachmentSheet = true
                        },
                        onScanPhotoClick = {
                            attachmentIsForDocumentsVault = true
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onCheckEligibilityWithDoc = { doc ->
                            viewModel.startNewChat()
                            viewModel.attachDocument(
                                AttachmentItem(
                                    uriString = doc.uriString.orEmpty(),
                                    displayName = doc.name,
                                    isImage = false,
                                )
                            )
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                            sendAndOpenConversation("Which government schemes can I apply for using my ${doc.name}?")
                        },
                        onDeleteDocument = viewModel::deleteDocument,
                    )
                }

                composable(GSaathiRoutes.APPLICATIONS) {
                    MyApplicationsScreen(
                        applications = applications,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                        onDiscoverSchemes = {
                            navController.navigate(GSaathiRoutes.DISCOVER) { launchSingleTop = true }
                        },
                        onAskHelpForApplication = { app ->
                            viewModel.startNewChat()
                            navController.popBackStack(GSaathiRoutes.HOME, inclusive = false)
                            sendAndOpenConversation("Help me with next steps for ${app.schemeName} (Ref: ${app.referenceId})")
                        },
                        onAdvanceStatus = viewModel::advanceApplicationStatus,
                        onDeleteApplication = viewModel::deleteApplication,
                    )
                }
            }
        }

        if (showAttachmentSheet) {
            AttachmentPickerSheet(
                strings = strings,
                onDismiss = { showAttachmentSheet = false },
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPickDocument = {
                    documentPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                },
            )
        }

        if (showVoiceFallbackDialog) {
            AlertDialog(
                onDismissRequest = { showVoiceFallbackDialog = false },
                title = { Text(strings.voiceInputTitle) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.voiceUnavailableHint,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        val quickSamples = listOf(
                            "मला शेतकरी योजना सांगा",
                            "छात्रवृत्ति के लिए पात्रता जांचें",
                            "Help me apply for a scholarship",
                        )
                        quickSamples.forEach { sample ->
                            OutlinedButton(
                                onClick = {
                                    viewModel.onComposerTextChanged(sample)
                                    showVoiceFallbackDialog = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                    ),
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showVoiceFallbackDialog = false },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(strings.close)
                    }
                },
            )
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri, fallback: String): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
}
