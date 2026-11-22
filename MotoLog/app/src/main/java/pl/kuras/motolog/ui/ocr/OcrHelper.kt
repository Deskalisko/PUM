package pl.kuras.motolog.ui.ocr

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

object OcrHelper {
    fun recognizeFromUri(context: Context, uri: Uri, onResult: (String) -> Unit) {
        try {
            val input = context.contentResolver.openInputStream(uri)
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            val bitmap = BitmapFactory.decodeStream(input, null, options)
            input?.close()
            if (bitmap == null) {
                onResult("")
                return
            }
            val image = InputImage.fromBitmap(bitmap, 0)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                .process(image)
                .addOnSuccessListener { result -> onResult(result.text) }
                .addOnFailureListener { onResult("") }
        } catch (error: Exception) {
            onResult("")
        }
    }
}
