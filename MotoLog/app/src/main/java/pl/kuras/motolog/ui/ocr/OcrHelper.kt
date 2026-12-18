package pl.kuras.motolog.ui.ocr

import android.content.Context
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.math.abs

object OcrHelper {

    private const val TAG = "MotoLogOCR"

    fun recognizeFromUri(
        context: Context,
        uri: Uri,
        onComplete: () -> Unit = {},
        onResult: (String) -> Unit
    ) {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        var client: com.google.mlkit.vision.text.TextRecognizer? = null
        try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            client = recognizer
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    val reconstructed = reconstructLines(result).ifBlank { result.text }
                    if (isDebuggable) {
                        Log.d(TAG, "=== RAW MLKIT TEXT ===\n${result.text}")
                        Log.d(TAG, "=== RECONSTRUCTED LINES ===\n$reconstructed")
                    }
                    onResult(reconstructed)
                }
                .addOnFailureListener { err ->
                    if (isDebuggable) {
                        Log.e(TAG, "OCR failed", err)
                    }
                    onResult("")
                }
                .addOnCompleteListener {
                    runCatching { recognizer.close() }
                    onComplete()
                }
        } catch (e: Exception) {
            if (isDebuggable) {
                Log.e(TAG, "OCR exception", e)
            }
            runCatching { client?.close() }
            onResult("")
            onComplete()
        }
    }

    /**
     * Merges ML Kit lines that share the same visual row (similar centerY) from left to right,
     * so left/right receipt columns (e.g. "Suma:" and "PLN 204.68") stay on one line.
     */
    private fun reconstructLines(result: Text): String {
        val items = result.textBlocks
            .flatMap { it.lines }
            .mapNotNull { line ->
                val box = line.boundingBox ?: return@mapNotNull null
                val text = line.text.trim()
                if (text.isEmpty()) return@mapNotNull null
                RowFragment(text = text, left = box.left, centerY = box.exactCenterY(), height = box.height().coerceAtLeast(1))
            }
        if (items.isEmpty()) return result.text

        val heights = items.map { it.height }.sorted()
        val medianHeight = heights[heights.size / 2].toFloat()
        val yTolerance = (medianHeight * 0.55f).coerceAtLeast(8f)

        val sorted = items.sortedBy { it.centerY }
        val rows = mutableListOf<MutableList<RowFragment>>()
        val rowCenters = mutableListOf<Float>()

        for (item in sorted) {
            val rowIdx = rowCenters.indexOfFirst { abs(it - item.centerY) <= yTolerance }
            if (rowIdx >= 0) {
                val row = rows[rowIdx]
                row.add(item)
                rowCenters[rowIdx] = row.map { it.centerY }.average().toFloat()
            } else {
                rows.add(mutableListOf(item))
                rowCenters.add(item.centerY)
            }
        }

        return rows.joinToString("\n") { row ->
            row.sortedBy { it.left }.joinToString(" ") { it.text }
        }
    }

    private data class RowFragment(
        val text: String,
        val left: Int,
        val centerY: Float,
        val height: Int
    )
}
