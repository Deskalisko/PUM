package pl.kuras.motolog.ui.components

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pl.kuras.motolog.domain.logic.PhotoCropMath
import pl.kuras.motolog.ui.i18n.LocalAccessibilitySettings
import pl.kuras.motolog.ui.i18n.tr
import pl.kuras.motolog.ui.icons.MotoIcons
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val MAX_PREVIEW_DIM = 1600
private const val OUTPUT_SIZE_PX = 1024

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclePhotoCropDialog(
    sourceUri: Uri,
    onDismiss: () -> Unit,
    onCropped: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val marginPx = with(LocalDensity.current) { 24.dp.roundToPx() }

    var bitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(sourceUri) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    var scale by rememberSaveable(sourceUri.toString()) { mutableFloatStateOf(1f) }
    var offsetXNorm by rememberSaveable(sourceUri.toString()) { mutableFloatStateOf(0f) }
    var offsetYNorm by rememberSaveable(sourceUri.toString()) { mutableFloatStateOf(0f) }
    var viewportPx by remember { mutableIntStateOf(0) }
    val offsetX = offsetXNorm * viewportPx.toFloat()
    val offsetY = offsetYNorm * viewportPx.toFloat()

    LaunchedEffect(bitmap, viewportPx) {
        val bmp = bitmap ?: return@LaunchedEffect
        if (viewportPx <= 0) return@LaunchedEffect
        val (cx, cy) = PhotoCropMath.clampOffset(
            bitmapWidth = bmp.width,
            bitmapHeight = bmp.height,
            viewportSizePx = viewportPx.toFloat(),
            scale = scale,
            offsetX = offsetXNorm * viewportPx.toFloat(),
            offsetY = offsetYNorm * viewportPx.toFloat()
        )
        offsetXNorm = cx / viewportPx.toFloat()
        offsetYNorm = cy / viewportPx.toFloat()
    }

    val loadErrorText = tr("Nie udało się wczytać zdjęcia.", "Could not load photo.")
    LaunchedEffect(sourceUri) {
        loadError = null
        bitmap = null
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > MAX_PREVIEW_DIM) {
                        val ratio = MAX_PREVIEW_DIM.toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * ratio).roundToInt().coerceAtLeast(1),
                            (h * ratio).roundToInt().coerceAtLeast(1)
                        )
                    }
                }
            }.getOrNull()
        }
        if (loaded == null) {
            loadError = loadErrorText
        } else {
            bitmap = loaded
        }
    }

    fun applyTransform(newScale: Float, newOffsetX: Float, newOffsetY: Float) {
        val bmp = bitmap ?: return
        if (viewportPx <= 0) return
        val clampedScale = newScale.coerceIn(1f, 4f)
        val (cx, cy) = PhotoCropMath.clampOffset(
            bitmapWidth = bmp.width,
            bitmapHeight = bmp.height,
            viewportSizePx = viewportPx.toFloat(),
            scale = clampedScale,
            offsetX = newOffsetX,
            offsetY = newOffsetY
        )
        scale = clampedScale
        offsetXNorm = cx / viewportPx.toFloat()
        offsetYNorm = cy / viewportPx.toFloat()
    }

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.fillMaxSize()) {
                TopAppBar(
                    title = { Text(tr("Wykadruj zdjęcie", "Crop photo")) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, enabled = !saving) {
                            Icon(painterResource(MotoIcons.Close), contentDescription = tr("Anuluj", "Cancel"))
                        }
                    },
                    actions = {
                        FilledTonalButton(
                            onClick = {
                                val bmp = bitmap ?: return@FilledTonalButton
                                if (viewportPx <= 0 || saving) return@FilledTonalButton
                                saving = true
                                scope.launch {
                                    val savedPath = withContext(Dispatchers.IO) {
                                        val rect = PhotoCropMath.computeCropRect(
                                            bitmapWidth = bmp.width,
                                            bitmapHeight = bmp.height,
                                            viewportSizePx = viewportPx.toFloat(),
                                            scale = scale,
                                            offsetX = offsetX,
                                            offsetY = offsetY
                                        )
                                        val cropped = Bitmap.createBitmap(bmp, rect.left, rect.top, rect.width, rect.height)
                                        val scaled = if (cropped.width != OUTPUT_SIZE_PX || cropped.height != OUTPUT_SIZE_PX) {
                                            Bitmap.createScaledBitmap(cropped, OUTPUT_SIZE_PX, OUTPUT_SIZE_PX, true).also {
                                                if (cropped !== bmp) cropped.recycle()
                                            }
                                        } else {
                                            cropped
                                        }
                                        val dir = File(context.filesDir, "vehicles").apply { mkdirs() }
                                        val file = File(dir, UUID.randomUUID().toString() + ".jpg")
                                        file.outputStream().use { out ->
                                            scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                                        }
                                        if (scaled !== bmp) scaled.recycle()
                                        file.absolutePath
                                    }
                                    saving = false
                                    onCropped(savedPath)
                                }
                            },
                            enabled = bitmap != null && !saving,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            if (saving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(tr("Zastosuj", "Apply"))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )

                val bmp = bitmap
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .clipToBounds()
                        .onSizeChanged { size ->
                            val cropSide = (min(size.width, size.height) - marginPx * 2).coerceAtLeast(1)
                            viewportPx = cropSide
                            applyTransform(scale, offsetXNorm * cropSide.toFloat(), offsetYNorm * cropSide.toFloat())
                        }
                        .then(
                            if (bmp != null) {
                                Modifier.pointerInput(bmp) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val currentViewport = viewportPx.toFloat()
                                        applyTransform(
                                            newScale = scale * zoom,
                                            newOffsetX = offsetXNorm * currentViewport + pan.x,
                                            newOffsetY = offsetYNorm * currentViewport + pan.y
                                        )
                                    }
                                }
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        loadError != null -> {
                            Text(
                                loadError!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        bmp == null -> {
                            CircularProgressIndicator()
                        }
                        else -> {
                            val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
                            val scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f)
                            val frameColor = MaterialTheme.colorScheme.primary
                            val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                            Canvas(Modifier.fillMaxSize()) {
                                val cropSize = viewportPx.toFloat().coerceAtLeast(1f)
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val cropLeft = cx - cropSize / 2f
                                val cropTop = cy - cropSize / 2f

                                val baseScale = max(cropSize / bmp.width.toFloat(), cropSize / bmp.height.toFloat())
                                val totalScale = baseScale * scale
                                val drawW = (bmp.width * totalScale).roundToInt().coerceAtLeast(1)
                                val drawH = (bmp.height * totalScale).roundToInt().coerceAtLeast(1)
                                val dstLeft = (cx - drawW / 2f + offsetX).roundToInt()
                                val dstTop = (cy - drawH / 2f + offsetY).roundToInt()

                                drawImage(
                                    image = imageBitmap,
                                    dstOffset = IntOffset(dstLeft, dstTop),
                                    dstSize = IntSize(drawW, drawH)
                                )

                                val cornerPx = 16.dp.toPx()
                                val scrimPath = Path().apply {
                                    fillType = PathFillType.EvenOdd
                                    addRect(Rect(0f, 0f, size.width, size.height))
                                    addRoundRect(
                                        RoundRect(
                                            left = cropLeft,
                                            top = cropTop,
                                            right = cropLeft + cropSize,
                                            bottom = cropTop + cropSize,
                                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                                        )
                                    )
                                }
                                drawPath(scrimPath, color = scrimColor)

                                val third = cropSize / 3f
                                for (i in 1..2) {
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(cropLeft + third * i, cropTop),
                                        end = Offset(cropLeft + third * i, cropTop + cropSize),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                    drawLine(
                                        color = gridColor,
                                        start = Offset(cropLeft, cropTop + third * i),
                                        end = Offset(cropLeft + cropSize, cropTop + third * i),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                drawRoundRect(
                                    color = frameColor,
                                    topLeft = Offset(cropLeft, cropTop),
                                    size = Size(cropSize, cropSize),
                                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                        }
                    }
                }
                if (LocalAccessibilitySettings.current.simpleGestures && bmp != null) {
                    val stepPx = 40f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(onClick = { applyTransform(scale, offsetX - stepPx, offsetY) }, modifier = Modifier.weight(1f)) { Text("←") }
                        FilledTonalButton(onClick = { applyTransform(scale, offsetX, offsetY - stepPx) }, modifier = Modifier.weight(1f)) { Text("↑") }
                        FilledTonalButton(onClick = { applyTransform(scale, offsetX, offsetY + stepPx) }, modifier = Modifier.weight(1f)) { Text("↓") }
                        FilledTonalButton(onClick = { applyTransform(scale, offsetX + stepPx, offsetY) }, modifier = Modifier.weight(1f)) { Text("→") }
                        FilledTonalButton(onClick = { applyTransform(scale - 0.25f, offsetX, offsetY) }, modifier = Modifier.weight(1f)) { Text("−") }
                        FilledTonalButton(onClick = { applyTransform(scale + 0.25f, offsetX, offsetY) }, modifier = Modifier.weight(1f)) { Text("+") }
                    }
                }
            }
        }
    }
}
