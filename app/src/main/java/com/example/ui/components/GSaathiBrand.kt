package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AttachmentItem
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalGSaathiColors

@Composable
fun GSaathiLogoIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Surface(
        modifier = modifier.height(size),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
    ) {
        Image(
            painter = painterResource(id = R.drawable.gsaathi_banner_logo),
            contentDescription = stringResource(R.string.cd_gsaathi_logo),
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .height(size)
                .padding(horizontal = 4.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun GSaathiHeroLogo(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
    ) {
        Image(
            painter = painterResource(id = R.drawable.gsaathi_banner_logo),
            contentDescription = stringResource(R.string.cd_gsaathi_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(88.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun GSaathiSparkleSymbol(
    modifier: Modifier = Modifier,
    containerSize: Dp = 64.dp,
    iconSize: Dp = 36.dp,
) {
    Surface(
        modifier = modifier.size(containerSize),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(4.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.gsaathi_banner_logo),
                contentDescription = stringResource(R.string.cd_gsaathi_sparkle),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(iconSize + 8.dp),
            )
        }
    }
}

@Composable
fun UserInitialsAvatar(
    initials: String,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 36.dp,
    onClick: (() -> Unit)? = null,
) {
    val containerModifier = if (onClick != null) {
        modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = containerModifier.semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
fun BottomComposer(
    text: String,
    onTextChange: (String) -> Unit,
    pendingAttachment: AttachmentItem?,
    onClearAttachment: () -> Unit,
    onAttachClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    isGenerating: Boolean,
    modifier: Modifier = Modifier,
    placeholderText: String? = null,
    languageHintText: String? = null,
) {
    val extendedColors = LocalGSaathiColors.current
    val canSend = (text.isNotBlank() || pendingAttachment != null) && !isGenerating
    val effectivePlaceholder = placeholderText ?: stringResource(R.string.composer_placeholder)
    val effectiveHint = languageHintText ?: stringResource(R.string.composer_language_hint)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pendingAttachment != null) {
                    AttachmentChip(
                        attachment = pendingAttachment,
                        onRemove = onClearAttachment,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }

                // Soft ice-blue input pill matching mockup
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .heightIn(min = 24.dp, max = 110.dp),
                    ) {
                        if (text.isEmpty()) {
                            Text(
                                text = effectivePlaceholder,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = DevanagariFontFamily,
                                ),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            )
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = onTextChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_input"),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = DevanagariFontFamily,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = { if (canSend) onSendClick() }
                            ),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = onAttachClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("attach_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AttachFile,
                                    contentDescription = stringResource(R.string.cd_attach_document),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Surface(
                            onClick = onVoiceClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("voice_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = stringResource(R.string.cd_voice_input),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    val sendContainerColor = if (canSend) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
                    }

                    Surface(
                        onClick = { if (canSend) onSendClick() },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_button"),
                        shape = CircleShape,
                        color = sendContainerColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = stringResource(R.string.cd_send_message),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = effectiveHint,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = DevanagariFontFamily,
            ),
            color = extendedColors.secondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun AttachmentChip(
    attachment: AttachmentItem,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (attachment.isImage) {
                AsyncImage(
                    model = attachment.uriString,
                    contentDescription = attachment.displayName,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = attachment.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Remove attachment",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentPickerSheet(
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Attach Document for Scheme Check",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            ListItem(
                headlineContent = { Text("Photo of Document / Certificate") },
                supportingContent = { Text("Select income, caste, or mark sheet photo via Photo Picker") },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier
                    .clickable {
                        onDismiss()
                        onPickPhoto()
                    }
                    .testTag("pick_photo_option"),
            )
            ListItem(
                headlineContent = { Text("PDF or Document File") },
                supportingContent = { Text("Choose a scheme circular or application PDF") },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                },
                modifier = Modifier
                    .clickable {
                        onDismiss()
                        onPickDocument()
                    }
                    .testTag("pick_pdf_option"),
            )
        }
    }
}
