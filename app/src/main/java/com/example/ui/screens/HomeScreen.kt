package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttachmentItem
import com.example.data.model.UserProfile
import com.example.ui.components.BottomComposer
import com.example.ui.components.GSaathiLogoIcon
import com.example.ui.components.GSaathiSparkleSymbol
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalizedUiStrings

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    composerText: String,
    pendingAttachment: AttachmentItem?,
    isGenerating: Boolean,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onOpenProfile: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onComposerTextChange: (String) -> Unit,
    onClearAttachment: () -> Unit,
    onAttachClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HomeTopAppBar(
                userProfile = userProfile,
                onOpenDrawer = onOpenDrawer,
                onNewChat = onNewChat,
                onOpenProfile = onOpenProfile,
            )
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
                isGenerating = isGenerating,
                placeholderText = strings.composerPlaceholder,
                languageHintText = strings.composerLanguageHint,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                // Greeting & AI Symbol
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    GSaathiSparkleSymbol(
                        containerSize = 64.dp,
                        iconSize = 36.dp,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = strings.greetingTitle,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = DevanagariFontFamily,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = strings.greetingSubtitle,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = DevanagariFontFamily,
                            ),
                            color = extendedColors.secondaryText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // 4 Suggested Prompt Cards in 2x2 Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PromptSuggestionCard(
                            icon = Icons.Outlined.School,
                            iconTint = MaterialTheme.colorScheme.primary,
                            label = strings.promptScholarships,
                            onClick = { onSuggestionClick(strings.promptScholarships) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prompt_card_scholarships"),
                        )
                        PromptSuggestionCard(
                            icon = Icons.Outlined.Agriculture,
                            iconTint = MaterialTheme.colorScheme.primary,
                            label = strings.promptFarmers,
                            onClick = { onSuggestionClick(strings.promptFarmers) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prompt_card_farmers"),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PromptSuggestionCard(
                            icon = Icons.Outlined.FactCheck,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            label = strings.promptEligibility,
                            onClick = { onSuggestionClick(strings.promptEligibility) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prompt_card_eligibility"),
                        )
                        PromptSuggestionCard(
                            icon = Icons.Outlined.Description,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            label = strings.promptApply,
                            onClick = { onSuggestionClick(strings.promptApply) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prompt_card_apply"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopAppBar(
    userProfile: UserProfile,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onOpenProfile: () -> Unit,
) {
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("menu_drawer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GSaathiLogoIcon(size = 26.dp)
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onNewChat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("new_chat_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = stringResource(R.string.cd_new_chat),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                UserInitialsAvatar(
                    initials = userProfile.initials,
                    contentDescriptionText = stringResource(R.string.cd_open_profile),
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("profile_avatar_button"),
                )
            }
        }
    }
}

@Composable
private fun PromptSuggestionCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 108.dp),
        shape = MaterialTheme.shapes.medium, // 16.dp rounded-md
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = DevanagariFontFamily,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
