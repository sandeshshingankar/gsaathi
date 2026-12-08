package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AttachmentItem
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalizedUiStrings
import com.example.ui.theme.fontFamilyForText

/**
 * Simplified, legible brand symbol for compact surfaces (app bar, assistant avatar, drawer header).
 * Keeps visual clarity at small sizes where full wordmark artwork would become illegible.
 */
@Composable
fun GSaathiSymbol(
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val navy = MaterialTheme.colorScheme.primary
    val teal = MaterialTheme.colorScheme.secondary
    val sparkColor = MaterialTheme.colorScheme.onPrimary

    Surface(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = contentDescriptionText },
        shape = RoundedCornerShape(10.dp),
        color = navy,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.16f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = w * 0.21f

            // Clean geometric 'G' arc
            drawArc(
                color = Color.White,
                startAngle = 22f,
                sweepAngle = 292f,
                useCenter = false,
                topLeft = Offset(stroke * 0.45f, stroke * 0.45f),
                size = Size(w - stroke * 0.9f, h - stroke * 0.9f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            // Teal horizontal crossbar finishing the 'G'
            drawRoundRect(
                color = if (teal == navy) Color(0xFF4FD1C5) else Color(0xFF4FD1C5),
                topLeft = Offset(w * 0.50f, h * 0.48f),
                size = Size(w * 0.44f, stroke * 0.95f),
                cornerRadius = CornerRadius(stroke * 0.4f, stroke * 0.4f),
            )
            // Subtle 4-point civic guidance spark at top-right
            val cx = w * 0.80f
            val cy = h * 0.20f
            val r = w * 0.15f
            val spark = Path().apply {
                moveTo(cx, cy - r)
                lineTo(cx + r * 0.32f, cy - r * 0.32f)
                lineTo(cx + r, cy)
                lineTo(cx + r * 0.32f, cy + r * 0.32f)
                lineTo(cx, cy + r)
                lineTo(cx - r * 0.32f, cy + r * 0.32f)
                lineTo(cx - r, cy)
                lineTo(cx - r * 0.32f, cy - r * 0.32f)
                close()
            }
            drawPath(path = spark, color = sparkColor)
        }
    }
}

/**
 * Compact header lockup combining GSaathiSymbol + crisp wordmark for top bar & drawer.
 */
@Composable
fun GSaathiBrandLockup(
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    symbolSize: Dp = 32.dp,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GSaathiSymbol(
            contentDescriptionText = contentDescriptionText,
            size = symbolSize,
        )
        Text(
            text = "GSaathi",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

/**
 * Hero wordmark card used exclusively on the Home welcome surface so the full GSaathi artwork
 * stays clear, sharp, and proportionate in both light and dark themes.
 */
@Composable
fun GSaathiHeroLogo(
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Image(
            painter = painterResource(id = R.drawable.gsaathi_banner_logo),
            contentDescription = contentDescriptionText,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(82.dp)
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

/**
 * Accessible user avatar guaranteeing at least a 48dp touch target when interactive.
 */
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
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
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

/**
 * Clean multiline message composer with >= 48dp interactive touch targets and localized hints.
 */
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
    strings: LocalizedUiStrings,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    val hasContent = text.isNotBlank() || pendingAttachment != null
    val canSend = hasContent && !isGenerating

    val sendBg by animateColorAsState(
        targetValue = if (canSend) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "send_btn_bg",
    )
    val sendFg by animateColorAsState(
        targetValue = if (canSend) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            extendedColors.secondaryText
        },
        animationSpec = tween(180),
        label = "send_btn_fg",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            shape = RoundedCornerShape(24.dp),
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
                AnimatedVisibility(
                    visible = pendingAttachment != null,
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(120)),
                ) {
                    if (pendingAttachment != null) {
                        AttachmentChip(
                            attachment = pendingAttachment,
                            removeCd = strings.removeAttachmentCd,
                            onRemove = onClearAttachment,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = extendedColors.userChatBubble,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .heightIn(min = 24.dp, max = 120.dp),
                    ) {
                        if (text.isEmpty()) {
                            Text(
                                text = strings.composerPlaceholder,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = fontFamilyForText(strings.composerPlaceholder),
                                ),
                                color = extendedColors.secondaryText,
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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AttachFile,
                                    contentDescription = strings.cdAttachDocument,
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
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Mic,
                                    contentDescription = strings.cdVoiceInput,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { if (canSend) onSendClick() },
                        enabled = canSend,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("send_button"),
                        shape = CircleShape,
                        color = sendBg,
                        contentColor = sendFg,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = strings.cdSendMessage,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = strings.composerLanguageHint,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = fontFamilyForText(strings.composerLanguageHint),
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
    removeCd: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, top = 2.dp, bottom = 2.dp, end = 2.dp),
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
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = removeCd,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentPickerSheet(
    strings: LocalizedUiStrings,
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
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = strings.attachDocumentTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
            ListItem(
                headlineContent = { Text(strings.pickPhotoTitle) },
                supportingContent = { Text(strings.pickPhotoSubtitle) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .clickable {
                        onDismiss()
                        onPickPhoto()
                    }
                    .testTag("pick_photo_option"),
            )
            ListItem(
                headlineContent = { Text(strings.pickDocumentTitle) },
                supportingContent = { Text(strings.pickDocumentSubtitle) },
                leadingContent = {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                },
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .clickable {
                        onDismiss()
                        onPickDocument()
                    }
                    .testTag("pick_pdf_option"),
            )
        }
    }
}

/**
 * Formats inline **bold** segments safely without displaying raw markdown asterisks to users.
 */
fun parseBoldAnnotatedText(raw: String): AnnotatedString {
    return buildAnnotatedString {
        var idx = 0
        while (idx < raw.length) {
            val start = raw.indexOf("**", startIndex = idx)
            if (start < 0) {
                append(raw.substring(idx))
                break
            }
            if (start > idx) {
                append(raw.substring(idx, start))
            }
            val end = raw.indexOf("**", startIndex = start + 2)
            if (end < 0) {
                append(raw.substring(start + 2))
                break
            }
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                append(raw.substring(start + 2, end))
            }
            idx = end + 2
        }
    }
}
