package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AttachmentItem
import com.example.data.model.ChatConversation
import com.example.data.model.ChatMessage
import com.example.data.model.SavedScheme
import com.example.data.model.UserProfile
import com.example.ui.AiChatUiState
import com.example.ui.components.BottomComposer
import com.example.ui.components.GSaathiSymbol
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.components.parseBoldAnnotatedText
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalGSaathiSpacing
import com.example.ui.theme.LocalizedUiStrings
import com.example.ui.theme.fontFamilyForText
import kotlinx.coroutines.launch

@Composable
fun ActiveConversationScreen(
    conversation: ChatConversation?,
    messages: List<ChatMessage>,
    savedSchemes: List<SavedScheme>,
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    isOnline: Boolean,
    streamState: AiChatUiState,
    isLiveAiEnabled: Boolean,
    composerText: String,
    pendingAttachment: AttachmentItem?,
    onBack: () -> Unit,
    onNewChat: () -> Unit,
    onOpenProfile: () -> Unit,
    onComposerTextChange: (String) -> Unit,
    onClearAttachment: () -> Unit,
    onAttachClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    onFollowUpClick: (String) -> Unit,
    onToggleSaveScheme: (name: String, summary: String) -> Unit,
    onRetryClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val extendedColors = LocalGSaathiColors.current
    val spacing = LocalGSaathiSpacing.current

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty()) {
            val target = if (streamState is AiChatUiState.Idle) {
                messages.lastIndex
            } else {
                messages.size
            }
            listState.animateScrollToItem(target.coerceAtLeast(0))
        }
    }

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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("conversation_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.cdNavigateBack,
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = conversation?.title ?: strings.appName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = fontFamilyForText(conversation?.title ?: strings.appName),
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.schemeAssistantSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.secondaryText,
                                maxLines = 1,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedButton(
                            onClick = onNewChat,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("conversation_new_chat_button"),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.newChat,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                        UserInitialsAvatar(
                            initials = userProfile.initials,
                            contentDescriptionText = strings.cdOpenProfile,
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("conversation_profile_button"),
                        )
                    }
                }
            }
        },
        bottomBar = {
            BottomComposer(
                text = composerText,
                onTextChange = onComposerTextChange,
                pendingAttachment = pendingAttachment,
                onClearAttachment = onClearAttachment,
                onAttachClick = onAttachClick,
                onVoiceClick = onVoiceClick,
                onSendClick = onSendClick,
                isGenerating = streamState is AiChatUiState.Loading || streamState is AiChatUiState.Streaming,
                strings = strings,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!isOnline || !isLiveAiEnabled) {
                val bannerTitle = if (!isOnline) strings.offlineBannerTitle else strings.previewModeBannerTitle
                val bannerBody = if (!isOnline) strings.offlineBannerBody else strings.previewModeBannerBody
                val bannerIcon = if (!isOnline) Icons.Outlined.CloudOff else Icons.Outlined.Info

                Surface(
                    color = extendedColors.warningContainer,
                    border = BorderStroke(1.dp, extendedColors.warning.copy(alpha = 0.28f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = spacing.contentMaxWidth)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = bannerIcon,
                            contentDescription = null,
                            tint = extendedColors.onWarningContainer,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = bannerTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = extendedColors.onWarningContainer,
                            )
                            Text(
                                text = bannerBody,
                                style = MaterialTheme.typography.labelMedium,
                                color = extendedColors.onWarningContainer,
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = spacing.contentMaxWidth),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (messages.isEmpty() && streamState is AiChatUiState.Idle) {
                    item(key = "empty_conversation") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                GSaathiSymbol(
                                    contentDescriptionText = strings.cdGSaathiLogo,
                                    size = 44.dp,
                                )
                                Text(
                                    text = strings.noMessagesTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = strings.noMessagesBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { message ->
                        if (message.isFromUser) {
                            UserMessageBubble(message = message)
                        } else {
                            val isSaved = message.schemeName != null &&
                                savedSchemes.any { it.name == message.schemeName }
                            AssistantMessageBlock(
                                message = message,
                                strings = strings,
                                isSchemeSaved = isSaved,
                                onCopyClick = {
                                    clipboard.setText(AnnotatedString(message.text))
                                    scope.launch {
                                        snackbarHostState.showSnackbar(strings.copiedSnackbar)
                                    }
                                },
                                onToggleSave = {
                                    val name = message.schemeName ?: return@AssistantMessageBlock
                                    onToggleSaveScheme(name, message.text)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isSaved) strings.removedSchemeSnackbar else strings.savedSchemeSnackbar
                                        )
                                    }
                                },
                                onFollowUpClick = onFollowUpClick,
                            )
                        }
                    }
                }

                when (streamState) {
                    is AiChatUiState.Loading -> {
                        item(key = "streaming_loading") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(vertical = 4.dp),
                            ) {
                                GSaathiSymbol(
                                    contentDescriptionText = strings.cdGSaathiLogo,
                                    size = 32.dp,
                                )
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.aiLoadingText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                )
                            }
                        }
                    }

                    is AiChatUiState.Streaming -> {
                        item(key = "streaming_partial") {
                            AssistantStreamingBlock(
                                partialText = streamState.partialText,
                                strings = strings,
                            )
                        }
                    }

                    is AiChatUiState.Error -> {
                        item(key = "stream_error") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                        Text(
                                            text = strings.aiUnavailableTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                    Text(
                                        text = streamState.message.ifBlank { strings.aiUnavailableMessage },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Button(
                                            onClick = onRetryClick,
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.retry)
                                        }
                                        TextButton(
                                            onClick = onDismissError,
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text(
                                                text = strings.dismiss,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AiChatUiState.Idle -> Unit
                }
            }
        }
    }
}

@Composable
private fun UserMessageBubble(message: ChatMessage) {
    val extendedColors = LocalGSaathiColors.current
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp),
            color = extendedColors.userChatBubble,
            contentColor = extendedColors.onUserChatBubble,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 316.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!message.attachmentName.isNullOrBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (message.attachmentIsImage && !message.attachmentUri.isNullOrBlank()) {
                            AsyncImage(
                                model = message.attachmentUri,
                                contentDescription = message.attachmentName,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = message.attachmentName,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = fontFamilyForText(message.text),
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantMessageBlock(
    message: ChatMessage,
    strings: LocalizedUiStrings,
    isSchemeSaved: Boolean,
    onCopyClick: () -> Unit,
    onToggleSave: () -> Unit,
    onFollowUpClick: (String) -> Unit,
) {
    val extendedColors = LocalGSaathiColors.current
    val formattedBody = remember(message.text) { parseBoldAnnotatedText(message.text) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GSaathiSymbol(
                contentDescriptionText = strings.cdGSaathiLogo,
                size = 30.dp,
            )
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (message.isPlaceholderResponse) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = strings.sampleGuidanceBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = formattedBody,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = fontFamilyForText(message.text),
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (message.schemeName != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.tealCardBg,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${strings.officialPortalReference}: ${message.schemeName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                Text(
                                    text = strings.verifyPortalNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extendedColors.secondaryText,
                                )
                            }
                        }
                    }
                }

                // Clear, labeled >= 48dp action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (message.schemeName != null) {
                        OutlinedButton(
                            onClick = onToggleSave,
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSchemeSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = if (isSchemeSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSchemeSaved) strings.savedSchemeLabel else strings.saveScheme,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    OutlinedButton(
                        onClick = onCopyClick,
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = strings.cdCopyResponse,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.copyResponse,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (message.suggestedFollowUps.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.suggestedFollowUpsLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = extendedColors.secondaryText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    message.suggestedFollowUps.forEach { followUp ->
                        AssistChip(
                            onClick = { onFollowUpClick(followUp) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = {
                                Text(
                                    text = followUp,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = fontFamilyForText(followUp),
                                    ),
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.primary,
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantStreamingBlock(
    partialText: String,
    strings: LocalizedUiStrings,
) {
    val formattedPartial = remember(partialText) { parseBoldAnnotatedText(partialText) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GSaathiSymbol(
                contentDescriptionText = strings.cdGSaathiLogo,
                size = 30.dp,
            )
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Surface(
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = formattedPartial,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = fontFamilyForText(partialText),
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
