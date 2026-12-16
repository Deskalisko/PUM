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
        var client: com.google.mlkit.vision.text.TextRecognizer? = null
        try {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            client = recognizer
            recognizer.process(image)
                .addOnSuccessListener { result -> onResult(result.text) }
                .addOnFailureListener { onResult("") }
                .addOnCompleteListener {
                    runCatching { recognizer.close() }
                    onComplete()
                }
        } catch (_: Exception) {
            runCatching { client?.close() }
            onResult("")
            onComplete()
        }
    }
}
