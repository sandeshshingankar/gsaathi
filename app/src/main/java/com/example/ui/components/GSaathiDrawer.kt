package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.GSaathiRoutes
import com.example.data.model.ChatConversation
import com.example.data.model.UserProfile
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalizedUiStrings
import com.example.ui.theme.fontFamilyForText

@Composable
fun GSaathiDrawerContent(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    currentRoute: String?,
    searchQuery: String,
    conversations: List<ChatConversation>,
    documentCount: Int,
    applicationCount: Int,
    activeConversationId: Long?,
    onCloseDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenDiscoverSchemes: () -> Unit,
    onOpenMyDocuments: () -> Unit,
    onOpenMyApplications: () -> Unit,
    onSelectConversation: (Long) -> Unit,
    onRenameConversation: (Long, String) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val extendedColors = LocalGSaathiColors.current
    var pendingRenameConvo by remember { mutableStateOf<ChatConversation?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var pendingDeleteConvo by remember { mutableStateOf<ChatConversation?>(null) }

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.width(320.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 8.dp),
        ) {
            // Header: Compact Brand Lockup + Close button (48dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                GSaathiBrandLockup(
                    contentDescriptionText = strings.cdGSaathiLogo,
                    symbolSize = 34.dp,
                )
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drawer_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = strings.closeDrawerCd,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Clearly identifiable New Chat primary pill (>= 48dp)
            Button(
                onClick = onNewChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 48.dp)
                    .testTag("drawer_new_chat_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.newChat,
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Chats bar (>= 48dp touch height, 48dp clear button)
            Surface(
                shape = CircleShape,
                color = extendedColors.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = extendedColors.secondaryText,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp),
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = strings.searchChats,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extendedColors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = fontFamilyForText(searchQuery),
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("drawer_search_input"),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.clearSearchCd,
                                tint = extendedColors.secondaryText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Core Navigation Destinations with clear active highlight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DrawerMenuRow(
                    icon = Icons.Outlined.Explore,
                    label = strings.discoverSchemes,
                    selected = currentRoute == GSaathiRoutes.DISCOVER,
                    badgeCount = null,
                    onClick = onOpenDiscoverSchemes,
                    modifier = Modifier.testTag("drawer_discover_schemes"),
                )
                DrawerMenuRow(
                    icon = Icons.Outlined.FolderOpen,
                    label = strings.myDocuments,
                    selected = currentRoute == GSaathiRoutes.DOCUMENTS,
                    badgeCount = documentCount,
                    onClick = onOpenMyDocuments,
                    modifier = Modifier.testTag("drawer_my_documents"),
                )
                DrawerMenuRow(
                    icon = Icons.Outlined.Assignment,
                    label = strings.myApplications,
                    selected = currentRoute == GSaathiRoutes.APPLICATIONS,
                    badgeCount = applicationCount,
                    onClick = onOpenMyApplications,
                    modifier = Modifier.testTag("drawer_my_applications"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))

            // Recent Conversations List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item(key = "recent_header") {
                    Text(
                        text = strings.recentConversations,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extendedColors.secondaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                if (conversations.isEmpty()) {
                    item(key = "drawer_empty_state") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extendedColors.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (searchQuery.isNotBlank()) {
                                        Icons.Outlined.SearchOff
                                    } else {
                                        Icons.Outlined.ChatBubbleOutline
                                    },
                                    contentDescription = null,
                                    tint = extendedColors.secondaryText,
                                    modifier = Modifier.size(24.dp),
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        strings.noMatchingChatsTitle
                                    } else {
                                        strings.noConversationsTitle
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        strings.noMatchingChatsBody
                                    } else {
                                        strings.noConversationsBody
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                    textAlign = TextAlign.Center,
                                )
                                if (searchQuery.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(strings.clearSearchCd)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(conversations, key = { it.id }) { convo ->
                        val isSelected = currentRoute == GSaathiRoutes.CONVERSATION &&
                            convo.id == activeConversationId
                        var menuExpanded by remember { mutableStateOf(false) }

                        Surface(
                            onClick = { onSelectConversation(convo.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        extendedColors.secondaryText
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = convo.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = fontFamilyForText(convo.title),
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuExpanded = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("chat_options_${convo.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.MoreVert,
                                            contentDescription = strings.cdChatOptions,
                                            tint = extendedColors.secondaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false },
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(strings.renameChat) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.DriveFileRenameOutline,
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                pendingRenameConvo = convo
                                                renameDraft = convo.title
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = strings.delete,
                                                    color = MaterialTheme.colorScheme.error,
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                pendingDeleteConvo = convo
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Bottom Footer: Settings + User Profile (both >= 48dp with active highlight)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DrawerMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = strings.settings,
                    selected = currentRoute == GSaathiRoutes.PROFILE,
                    badgeCount = null,
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("drawer_settings_button"),
                )

                val profileSelected = currentRoute == GSaathiRoutes.PROFILE
                Surface(
                    onClick = onOpenProfile,
                    shape = RoundedCornerShape(14.dp),
                    color = if (profileSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        extendedColors.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("drawer_profile_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = userProfile.initials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            Column {
                                Text(
                                    text = userProfile.fullName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = userProfile.location,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extendedColors.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = strings.cdOpenProfile,
                            tint = extendedColors.secondaryText,
                        )
                    }
                }
            }
        }
    }

    pendingRenameConvo?.let { convo ->
        AlertDialog(
            onDismissRequest = { pendingRenameConvo = null },
            title = { Text(strings.renameChatTitle) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    placeholder = { Text(strings.renameChatPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameConversation(convo.id, renameDraft)
                        pendingRenameConvo = null
                    },
                    enabled = renameDraft.trim().isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRenameConvo = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }

    pendingDeleteConvo?.let { convo ->
        AlertDialog(
            onDismissRequest = { pendingDeleteConvo = null },
            title = { Text(strings.deleteChatTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = convo.title,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = strings.deleteChatMessage,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteConversation(convo.id)
                        pendingDeleteConvo = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteConvo = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeCount: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badgeCount != null) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        extendedColors.surfaceContainerLow
                    },
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            extendedColors.secondaryText
                        },
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}
