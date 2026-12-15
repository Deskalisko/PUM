package pl.kuras.motolog.ui.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

object OcrHelper {
    fun recognizeFromUri(
        context: Context,
        uri: Uri,
        onComplete: () -> Unit = {},
        onResult: (String) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, uri)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                .process(image)
                .addOnSuccessListener { result -> onResult(result.text) }
                .addOnFailureListener { onResult("") }
                .addOnCompleteListener { onComplete() }
        } catch (_: Exception) {
            onResult("")
            onComplete()
        }
    }
}
