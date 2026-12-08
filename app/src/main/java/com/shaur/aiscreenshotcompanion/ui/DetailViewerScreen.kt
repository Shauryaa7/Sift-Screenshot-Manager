package com.shaur.aiscreenshotcompanion.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import com.shaur.aiscreenshotcompanion.ui.theme.GlassAccent
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBgPrimary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBgSecondary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassBorder
import com.shaur.aiscreenshotcompanion.ui.theme.GlassFavorite
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurface
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceSecondary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassOnSurfaceTertiary
import com.shaur.aiscreenshotcompanion.ui.theme.GlassPaneElevated
import com.shaur.aiscreenshotcompanion.ui.theme.GlassSheetSurface
import com.shaur.aiscreenshotcompanion.ui.theme.SiftBackground
import com.shaur.aiscreenshotcompanion.util.MediaStoreActions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailViewerScreen(
    screenshot: ScreenshotEntity?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onFavoriteChange: (Long, Boolean) -> Unit = { _, _ -> },
    onDeleteRequest: (ScreenshotEntity) -> Unit = {},
    onRetryOcr: (Long) -> Unit = {}
) {
    var showOcrText by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var detailVisible by remember(screenshot?.mediaStoreId) { mutableStateOf(false) }
    LaunchedEffect(screenshot?.mediaStoreId) { detailVisible = true }
    val detailScale by animateFloatAsState(
        targetValue = if (detailVisible) 1f else 0.985f,
        animationSpec = tween(180),
        label = "detailEntrance"
    )
    val detailAlpha by animateFloatAsState(
        targetValue = if (detailVisible) 1f else 0f,
        animationSpec = tween(180),
        label = "detailFade"
    )
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    BackHandler {
        when {
            showInfo -> showInfo = false
            showOcrText -> showOcrText = false
            else -> onBack()
        }
    }

    val date = remember(screenshot?.dateAdded) { screenshot?.dateAdded?.let { Date(it * 1000L) } }
    val addedAt = remember(screenshot?.dateAdded) {
        date?.let { SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(it) }.orEmpty()
    }

    SiftBackground(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = detailScale
                scaleY = detailScale
                alpha = detailAlpha
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                /* ── Viewer top bar ── */
                Surface(
                    color = GlassBgPrimary,
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(64.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (showOcrText) showOcrText = false else onBack() },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = if (showOcrText) "Back to screenshot" else "Back to gallery",
                                tint = GlassOnSurface
                            )
                        }
                        Text(
                            if (showOcrText) "Screenshot text" else screenshot?.fileName ?: "Screenshot",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = GlassOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        )
                        if (!showOcrText && screenshot != null) {
                            IconButton(onClick = {
                                onFavoriteChange(screenshot.mediaStoreId, !screenshot.isFavorite)
                            }) {
                                Icon(
                                    if (screenshot.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (screenshot.isFavorite) "Remove favorite" else "Add favorite",
                                    tint = if (screenshot.isFavorite) GlassFavorite else GlassOnSurface
                                )
                            }
                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(Icons.Outlined.MoreVert, "More actions", tint = GlassOnSurface)
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Copy text") },
                                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                        onClick = { showMenu = false; showOcrText = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share image") },
                                        leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                        onClick = {
                                            showMenu = false
                                            screenshot.let { item ->
                                                MediaStoreActions.shareImage(context, Uri.parse(item.uri), item.mimeType)
                                                    .onFailure { error ->
                                                        scope.launch {
                                                            snackbar.showSnackbar(
                                                                error.localizedMessage ?: "Could not share screenshot"
                                                            )
                                                        }
                                                    }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Open with…") },
                                        leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                        onClick = {
                                            showMenu = false
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(
                                                        Uri.parse(screenshot.uri),
                                                        screenshot.mimeType.ifBlank { "image/*" }
                                                    )
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(
                                                    Intent.createChooser(intent, "Open screenshot with")
                                                )
                                            }.onFailure { error ->
                                                scope.launch {
                                                    snackbar.showSnackbar(
                                                        error.localizedMessage ?: "No app can open this screenshot"
                                                    )
                                                }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Screenshot info") },
                                        leadingIcon = { Icon(Icons.Outlined.Info, null) },
                                        onClick = { showMenu = false; showInfo = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete screenshot") },
                                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null) },
                                        onClick = { showMenu = false; showDeleteConfirm = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (screenshot == null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    Alignment.Center
                ) {
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Screenshot no longer accessible",
                            style = MaterialTheme.typography.titleMedium,
                            color = GlassOnSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) { Text("Back to library") }
                    }
                }
            } else if (showOcrText) {
                OcrTextScreen(
                    text = screenshot.ocrText.orEmpty(),
                    status = screenshot.ocrStatus,
                    error = screenshot.ocrError,
                    onRetry = {
                        onRetryOcr(screenshot.mediaStoreId)
                        scope.launch { snackbar.showSnackbar("OCR queued") }
                    },
                    onShareSelected = { selected ->
                        runCatching {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, selected)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share selected text"))
                        }.onFailure { error ->
                            scope.launch {
                                snackbar.showSnackbar(
                                    error.localizedMessage ?: "Could not share selected text"
                                )
                            }
                        }
                    },
                    showMessage = { message -> scope.launch { snackbar.showSnackbar(message) } },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            } else {
                /* ── Image viewer with pinch-to-zoom ── */
                var scale by remember(screenshot.mediaStoreId) { mutableFloatStateOf(1f) }
                var offsetX by remember(screenshot.mediaStoreId) { mutableFloatStateOf(0f) }
                var offsetY by remember(screenshot.mediaStoreId) { mutableFloatStateOf(0f) }
                var viewport by remember(screenshot.mediaStoreId) { mutableStateOf(IntSize.Zero) }
                val imageAspect =
                    if (screenshot.width > 0 && screenshot.height > 0) screenshot.width.toFloat() / screenshot.height else .75f

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(bottom = 16.dp)
                ) {
                    /* ── Screenshot frame ── */
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassBgSecondary)
                            .border(
                                BorderStroke(1.dp, GlassBorder),
                                RoundedCornerShape(16.dp)
                            )
                            .onSizeChanged { viewport = it },
                        contentAlignment = Alignment.Center
                    ) {
                        SubcomposeAsyncImage(
                            model = Uri.parse(screenshot.uri),
                            contentDescription = "${screenshot.fileName}, added $addedAt",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                )
                                .pointerInput(screenshot.mediaStoreId, viewport, imageAspect) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val newScale = (scale * zoom).coerceIn(1f, 5f)
                                        scale = newScale
                                        val width = viewport.width.toFloat()
                                        val height = viewport.height.toFloat()
                                        val baseWidth = min(width, height * imageAspect)
                                        val baseHeight = min(height, width / imageAspect)
                                        val maxX =
                                            ((baseWidth * newScale - width) / 2f).coerceAtLeast(0f)
                                        val maxY =
                                            ((baseHeight * newScale - height) / 2f).coerceAtLeast(0f)
                                        if (newScale == 1f) {
                                            offsetX = 0f; offsetY = 0f
                                        } else {
                                            offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                            offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                        }
                                    }
                                },
                            loading = {
                                Text(
                                    "Loading screenshot…",
                                    color = GlassOnSurfaceTertiary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            error = {
                                Text(
                                    "Could not load this image",
                                    color = GlassOnSurfaceTertiary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        )
                    }

                    /* ── Screenshot metadata ── */
                    Surface(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = GlassPaneElevated,
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                            Text(
                                "Added to library",
                                style = MaterialTheme.typography.labelMedium,
                                color = GlassOnSurfaceTertiary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                addedAt,
                                style = MaterialTheme.typography.titleMedium,
                                color = GlassOnSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                screenshot.fileName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GlassOnSurfaceSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    /* ── Screenshot info sheet ── */
    if (showInfo && screenshot != null) {
        ModalBottomSheet(
            onDismissRequest = { showInfo = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = GlassSheetSurface
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    "Screenshot info",
                    style = MaterialTheme.typography.titleLarge,
                    color = GlassOnSurface
                )
                Spacer(Modifier.height(16.dp))
                InfoRow("Filename", screenshot.fileName)
                InfoRow("Added to library", addedAt)
                InfoRow(
                    "Dimensions",
                    if (screenshot.width > 0 && screenshot.height > 0) "${screenshot.width} × ${screenshot.height}" else null
                )
                InfoRow("File size", screenshot.size.takeIf { it > 0 }?.let(::formatBytes))
                InfoRow("Type", screenshot.mimeType.takeIf(String::isNotBlank))
                InfoRow("OCR", screenshot.ocrStatus.lowercase().replaceFirstChar(Char::uppercase))
                screenshot.ocrProcessedAt?.let {
                    InfoRow(
                        "OCR processed",
                        SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(it))
                    )
                }
            }
        }
    }

    /* ── Delete confirmation ── */
    if (showDeleteConfirm && screenshot != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = GlassSheetSurface,
            title = { Text("Delete screenshot?", color = GlassOnSurface) },
            text = {
                Text(
                    "This removes the image from your device. Android may ask you to confirm the deletion.",
                    color = GlassOnSurfaceSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false; onDeleteRequest(screenshot)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = GlassOnSurfaceTertiary,
            modifier = Modifier.weight(.8f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = GlassOnSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.2f)
        )
    }
}

private fun formatBytes(size: Long): String = when {
    size >= 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f MB", size / (1024.0 * 1024.0))
    size >= 1024L -> String.format(Locale.getDefault(), "%.0f KB", size / 1024.0)
    else -> "$size B"
}
