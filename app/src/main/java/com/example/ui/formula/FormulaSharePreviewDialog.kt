package com.example.ui.formula

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.elasticOverscroll
import com.example.formula.share.FormulaCardVariant
import com.example.formula.share.FormulaImageExporter
import com.example.formula.share.FormulaShareCardData
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Preview-before-share dialog for exported CALQ formula PNG cards.
 *
 * Renders the card off the main thread into a single reusable [Bitmap], shows
 * exact card dimensions and variant badge, guards against duplicate taps, and
 * supports both native Android sharing (`FileProvider`) and scoped-storage saving
 * (`MediaStore`, zero broad storage permissions).
 */
@Composable
fun FormulaSharePreviewDialog(
    cardData: FormulaShareCardData,
    onDismiss: () -> Unit,
    onLaunchShare: ((android.content.Intent) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = LocalCalqColors.current
    val scope = rememberCoroutineScope()

    var previewBitmap by remember(cardData) { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember(cardData) { mutableStateOf(true) }
    var renderError by remember(cardData) { mutableStateOf<String?>(null) }
    var renderAttempt by remember(cardData) { mutableStateOf(0) }

    var isSharing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var savedConfirmation by remember(cardData) { mutableStateOf<String?>(null) }
    var actionError by remember(cardData) { mutableStateOf<String?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { destinationUri ->
        if (destinationUri == null) return@rememberLauncherForActivityResult
        val bmp = previewBitmap ?: return@rememberLauncherForActivityResult
        if (bmp.isRecycled) {
            actionError = "Formula image is no longer available."
            return@rememberLauncherForActivityResult
        }
        isSaving = true
        actionError = null
        savedConfirmation = null
        scope.launch {
            val saveResult = FormulaImageExporter.writePngToUri(
                context = context,
                bitmap = bmp,
                destinationUri = destinationUri
            )
            isSaving = false
            saveResult.fold(
                onSuccess = {
                    savedConfirmation = "Image saved"
                },
                onFailure = { err ->
                    if (err is CancellationException) throw err
                    actionError = err.message ?: "Unable to save image."
                }
            )
        }
    }

    LaunchedEffect(cardData, renderAttempt) {
        isRendering = true
        renderError = null
        actionError = null
        savedConfirmation = null
        try {
            val result = FormulaImageExporter.renderBitmapAsync(context, cardData)
            result.fold(
                onSuccess = { rendered ->
                    val previous = previewBitmap
                    previewBitmap = rendered
                    if (previous != null && previous !== rendered && !previous.isRecycled) {
                        previous.recycle()
                    }
                    isRendering = false
                },
                onFailure = { error ->
                    if (error is CancellationException) throw error
                    renderError = error.message ?: "Unable to render formula image."
                    isRendering = false
                }
            )
        } catch (ce: CancellationException) {
            throw ce
        }
    }

    // Recycle preview bitmap cleanly only after Compose leaves this dialog
    DisposableEffect(Unit) {
        onDispose {
            val current = previewBitmap
            previewBitmap = null
            if (current != null && !current.isRecycled) {
                current.recycle()
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isSharing && !isSaving) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = CalqShapes.lg,
            color = colors.background,
            border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("formula_share_preview_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Share formula image",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val variantLabel = if (cardData.variant == FormulaCardVariant.CALCULATED) {
                            "Calculated result"
                        } else {
                            "Reference card"
                        }
                        val sizeText = previewBitmap?.takeIf { !it.isRecycled }?.let {
                            " · ${it.width}×${it.height} PNG"
                        }.orEmpty()
                        Text(
                            text = "$variantLabel$sizeText",
                            style = CalqMonoTypography.monoSmall,
                            color = if (cardData.variant == FormulaCardVariant.CALCULATED) {
                                colors.primary
                            } else {
                                colors.onSurfaceVariant
                            },
                            modifier = Modifier.testTag("formula_share_variant_label")
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSharing && !isSaving,
                        modifier = Modifier
                            .size(CalqSpacing.touchTarget)
                            .testTag("formula_share_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close share preview",
                            tint = colors.onSurface
                        )
                    }
                }

                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

                // Preview Canvas Region (scrollable & flexible so header/actions stay pinned on every screen height)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 520.dp)
                        .elasticOverscroll(Orientation.Vertical)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val bitmap = previewBitmap?.takeIf { !it.isRecycled }
                    when {
                        isRendering -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 5f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = colors.primary,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Rendering formula card…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        renderError != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp)
                                    .testTag("formula_share_error_state"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = colors.error,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = renderError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface
                                )
                                OutlinedButton(
                                    onClick = { renderAttempt++ },
                                    shape = CalqShapes.default,
                                    border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                                    modifier = Modifier.defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                ) {
                                    Text("Try again")
                                }
                            }
                        }
                        bitmap != null -> {
                            Surface(
                                shape = CalqShapes.md,
                                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Preview of ${cardData.title} formula card",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("formula_share_preview_image")
                                )
                            }
                        }
                    }

                    // Inline action feedback (saved confirmation or share/save error)
                    savedConfirmation?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("formula_share_saved_banner")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.primary
                            )
                        }
                    }

                    actionError?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("formula_share_action_error")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

                // Footer Actions (all >= 48dp touch target)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val canAct = previewBitmap != null && !previewBitmap!!.isRecycled && !isRendering && !isSharing && !isSaving

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val bmp = previewBitmap ?: return@OutlinedButton
                                if (!canAct) return@OutlinedButton
                                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                                    actionError = null
                                    savedConfirmation = null
                                    createDocumentLauncher.launch(cardData.suggestedFileName)
                                } else {
                                    isSaving = true
                                    actionError = null
                                    savedConfirmation = null
                                    scope.launch {
                                        val saveResult = FormulaImageExporter.saveImageToGallery(
                                            context = context,
                                            bitmap = bmp,
                                            suggestedFileName = cardData.suggestedFileName
                                        )
                                        isSaving = false
                                        saveResult.fold(
                                            onSuccess = {
                                                savedConfirmation = "Saved to Pictures/CALQ"
                                            },
                                            onFailure = { err ->
                                                if (err is CancellationException) throw err
                                                actionError = err.message ?: "Unable to save image."
                                            }
                                        )
                                    }
                                }
                            },
                            enabled = canAct,
                            shape = CalqShapes.default,
                            border = BorderStroke(CalqSpacing.divider, colors.gridBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                .testTag("formula_save_image_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSaving) "Saving…" else "Save image",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                val bmp = previewBitmap ?: return@Button
                                if (!canAct) return@Button
                                isSharing = true
                                actionError = null
                                scope.launch {
                                    val exportResult = FormulaImageExporter.writePngToCache(
                                        context = context,
                                        bitmap = bmp,
                                        suggestedFileName = cardData.suggestedFileName
                                    )
                                    isSharing = false
                                    exportResult.fold(
                                        onSuccess = { file ->
                                            runCatching {
                                                val intent = FormulaImageExporter.createShareIntent(
                                                    context = context,
                                                    pngFile = file,
                                                    subject = cardData.shareSubject
                                                )
                                                if (onLaunchShare != null) {
                                                    onLaunchShare(intent)
                                                } else {
                                                    context.startActivity(intent)
                                                }
                                            }.onFailure { err ->
                                                actionError = err.message ?: "No app available to share image."
                                            }
                                        },
                                        onFailure = { err ->
                                            if (err is CancellationException) throw err
                                            actionError = err.message ?: "Unable to prepare formula image."
                                        }
                                    )
                                }
                            },
                            enabled = canAct,
                            shape = CalqShapes.default,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                                .testTag("formula_share_confirm_button")
                        ) {
                            if (isSharing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSharing) "Preparing…" else "Share",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSharing && !isSaving,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                            .testTag("formula_share_cancel_button")
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
