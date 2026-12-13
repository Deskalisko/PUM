package pl.kuras.motolog.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.kuras.motolog.domain.logic.PhotoCropMath

class PhotoCropMathTest {

    @Test
    fun clampOffset_preventsEmptyBarsForPortraitPhoto() {
        val (x, y) = PhotoCropMath.clampOffset(
            bitmapWidth = 1080,
            bitmapHeight = 1920,
            viewportSizePx = 1000f,
            scale = 1f,
            offsetX = 5000f,
            offsetY = -5000f
        )
        assertEquals(0f, x, 0.01f)
        assertTrue(y < 0f && y > -500f)
    }

    @Test
    fun computeCropRect_landscapeCenteredAtScale1_producesCenteredSquare() {
        val rect = PhotoCropMath.computeCropRect(
            bitmapWidth = 1920,
            bitmapHeight = 1080,
            viewportSizePx = 900f,
            scale = 1f,
            offsetX = 0f,
            offsetY = 0f
        )
        assertEquals(1080, rect.width)
        assertEquals(1080, rect.height)
        assertEquals(420, rect.left)
        assertEquals(0, rect.top)
    }

    @Test
    fun computeCropRect_portraitWithZoomAndExtremeOffset_staysWithinBitmapBounds() {
        val rect = PhotoCropMath.computeCropRect(
            bitmapWidth = 1080,
            bitmapHeight = 1920,
            viewportSizePx = 1000f,
            scale = 2.5f,
            offsetX = 5000f,
            offsetY = -5000f
        )
        assertEquals(rect.width, rect.height)
        assertTrue(rect.width in 1..1080)
        assertTrue(rect.left >= 0 && rect.left + rect.width <= 1080)
        assertTrue(rect.top >= 0 && rect.top + rect.height <= 1920)
    }

    @Test
    fun computeCropRect_squareBitmapAtScale1_returnsFullSquare() {
        val rect = PhotoCropMath.computeCropRect(
            bitmapWidth = 1000,
            bitmapHeight = 1000,
            viewportSizePx = 800f,
            scale = 1f,
            offsetX = 200f,
            offsetY = -200f
        )
        assertEquals(0, rect.left)
        assertEquals(0, rect.top)
        assertEquals(1000, rect.width)
        assertEquals(1000, rect.height)
    }
}
