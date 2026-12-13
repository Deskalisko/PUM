package pl.kuras.motolog.domain.logic

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CropRect(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int
)

object PhotoCropMath {

    fun clampOffset(
        bitmapWidth: Int,
        bitmapHeight: Int,
        viewportSizePx: Float,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): Pair<Float, Float> {
        if (bitmapWidth <= 0 || bitmapHeight <= 0 || viewportSizePx <= 0f) return 0f to 0f
        val safeScale = scale.coerceAtLeast(1f)
        val baseScale = max(viewportSizePx / bitmapWidth, viewportSizePx / bitmapHeight)
        val totalScale = baseScale * safeScale
        val maxX = max(0f, (bitmapWidth * totalScale - viewportSizePx) / 2f)
        val maxY = max(0f, (bitmapHeight * totalScale - viewportSizePx) / 2f)
        return offsetX.coerceIn(-maxX, maxX) to offsetY.coerceIn(-maxY, maxY)
    }

    fun computeCropRect(
        bitmapWidth: Int,
        bitmapHeight: Int,
        viewportSizePx: Float,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ): CropRect {
        if (bitmapWidth <= 0 || bitmapHeight <= 0 || viewportSizePx <= 0f) {
            return CropRect(0, 0, max(1, bitmapWidth), max(1, bitmapHeight))
        }
        val safeScale = scale.coerceAtLeast(1f)
        val baseScale = max(viewportSizePx / bitmapWidth, viewportSizePx / bitmapHeight)
        val totalScale = baseScale * safeScale
        val (clampedX, clampedY) = clampOffset(bitmapWidth, bitmapHeight, viewportSizePx, safeScale, offsetX, offsetY)

        val cropSizeF = (viewportSizePx / totalScale).coerceAtMost(min(bitmapWidth, bitmapHeight).toFloat())
        val cropSize = cropSizeF.roundToInt().coerceIn(1, min(bitmapWidth, bitmapHeight))

        val centerX = bitmapWidth / 2f - clampedX / totalScale
        val centerY = bitmapHeight / 2f - clampedY / totalScale

        val left = (centerX - cropSize / 2f).roundToInt().coerceIn(0, bitmapWidth - cropSize)
        val top = (centerY - cropSize / 2f).roundToInt().coerceIn(0, bitmapHeight - cropSize)
        return CropRect(left = left, top = top, width = cropSize, height = cropSize)
    }
}
