package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.UserDocument
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalGSaathiSpacing
import com.example.ui.theme.LocalizedUiStrings
import kotlinx.coroutines.launch

@Composable
fun MyDocumentsScreen(
    documents: List<UserDocument>,
    strings: LocalizedUiStrings,
    onBack: () -> Unit,
    onUploadDocumentClick: () -> Unit,
    onScanPhotoClick: () -> Unit,
    onCheckEligibilityWithDoc: (UserDocument) -> Unit,
    onDeleteDocument: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    val spacing = LocalGSaathiSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var pendingViewDoc by remember { mutableStateOf<UserDocument?>(null) }
    var pendingDeleteDoc by remember { mutableStateOf<UserDocument?>(null) }
    var showScanInfoDialog by remember { mutableStateOf(false) }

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
                            .testTag("documents_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cdNavigateBack,
                        )
                    }
                    Text(
                        text = strings.myDocuments,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .widthIn(max = spacing.contentMaxWidth),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "documents_prototype_notice") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.warningContainer,
                        border = BorderStroke(1.dp, extendedColors.warning.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = extendedColors.onWarningContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.documentsPrototypeNotice,
                                style = MaterialTheme.typography.labelMedium,
                                color = extendedColors.onWarningContainer,
                            )
                        }
                    }
                }

                // Clear non-technical Upload Document & Scan Document actions (>= 48dp)
                item(key = "documents_primary_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onUploadDocumentClick,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("upload_document_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.uploadDocument)
                        }
                        OutlinedButton(
                            onClick = { showScanInfoDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("scan_document_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DocumentScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.scanDocument)
                        }
                    }
                }

                if (documents.isEmpty()) {
                    item(key = "documents_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp),
                                )
                                Text(
                                    text = strings.documentsEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = strings.documentsEmptyBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = onUploadDocumentClick,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(strings.uploadDocument)
                                }
                            }
                        }
                    }
                } else {
                    items(documents, key = { it.id }) { doc ->
                        val isSample = doc.status.contains("sample", ignoreCase = true) ||
                            doc.status.equals("Verified", ignoreCase = true)
                        val badgeBg = if (isSample) {
                            extendedColors.warningContainer
                        } else {
                            extendedColors.successContainer
                        }
                        val badgeFg = if (isSample) {
                            extendedColors.onWarningContainer
                        } else {
                            extendedColors.onSuccessContainer
                        }
                        val badgeIcon = if (isSample) Icons.Outlined.Info else Icons.Outlined.CheckCircle

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Column {
                                            Text(
                                                text = doc.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "${doc.docType} • ${doc.updatedDateLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = extendedColors.secondaryText,
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = badgeBg,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = badgeIcon,
                                                contentDescription = null,
                                                tint = badgeFg,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Text(
                                                text = strings.localizeDocumentStatus(doc.status),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = badgeFg,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { pendingViewDoc = doc },
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .heightIn(min = 48.dp)
                                            .testTag("view_doc_${doc.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.viewDocument,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Button(
                                        onClick = { onCheckEligibilityWithDoc(doc) },
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .heightIn(min = 48.dp)
                                            .testTag("check_doc_eligibility_${doc.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.FactCheck,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.checkEligibility,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteDoc = doc },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_doc_${doc.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.cdDeleteDocument,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingViewDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { pendingViewDoc = null },
            title = { Text(strings.documentPreviewTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = doc.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${doc.docType} • ${doc.updatedDateLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.secondaryText,
                    )
                    if (!doc.uriString.isNullOrBlank() && doc.docType.contains("Photo", ignoreCase = true)) {
                        AsyncImage(
                            model = doc.uriString,
                            contentDescription = doc.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extendedColors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.documentLocalOnlyNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = extendedColors.secondaryText,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingViewDoc = null
                        onCheckEligibilityWithDoc(doc)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.checkEligibility)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingViewDoc = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.close)
                }
            },
        )
    }

    pendingDeleteDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDoc = null },
            title = { Text(strings.deleteDocumentTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = doc.name,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = strings.deleteDocumentMessage,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDocument(doc.id)
                        pendingDeleteDoc = null
                        scope.launch {
                            snackbarHostState.showSnackbar(strings.documentDeletedSnackbar)
                        }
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
                    onClick = { pendingDeleteDoc = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }

    if (showScanInfoDialog) {
        AlertDialog(
            onDismissRequest = { showScanInfoDialog = false },
            title = { Text(strings.scanNotAvailableTitle) },
            text = {
                Text(
                    text = strings.scanNotAvailableBody,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showScanInfoDialog = false
                        onScanPhotoClick()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.choosePhotoInstead)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showScanInfoDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
