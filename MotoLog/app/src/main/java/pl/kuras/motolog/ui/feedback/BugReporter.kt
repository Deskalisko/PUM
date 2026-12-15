package pl.kuras.motolog.ui.feedback

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

object BugReporter {

    // Publiczny adres Cloudflare Workera
    const val BUG_REPORT_URL = "https://motolog-bug-report.apkpumdeskal.workers.dev"

    const val MAX_SCREENSHOTS = 2
    private const val MAX_SCREENSHOT_DIM = 1600
    private const val TIMEOUT_MS = 20_000

    sealed class ReportResult {
        data class Success(val issueNumber: Int?, val issueUrl: String?) : ReportResult()
        data class Failure(val reason: String) : ReportResult()
    }

    suspend fun send(
        context: Context,
        title: String,
        description: String,
        screenshotUris: List<Uri>,
        english: Boolean
    ): ReportResult = withContext(Dispatchers.IO) {
        if (BUG_REPORT_URL.isBlank()) {
            return@withContext ReportResult.Failure(
                if (english) "Bug report endpoint is not configured yet (BUG_REPORT_URL)."
                else "Nie skonfigurowano jeszcze adresu Workera (BUG_REPORT_URL)."
            )
        }

        val encodedScreenshots = mutableListOf<String>()
        for (uri in screenshotUris.take(MAX_SCREENSHOTS)) {
            val encoded = encodeScreenshot(context, uri) ?: return@withContext ReportResult.Failure(
                if (english) "Could not read one of the selected screenshots."
                else "Nie udało się odczytać jednego z wybranych zrzutów ekranu."
            )
            encodedScreenshots.add(encoded)
        }

        val pkgInfo = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
        val versionName = pkgInfo?.versionName ?: "1.0"
        val deviceInfo = buildString {
            appendLine("App: MotoLog $versionName")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            append("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        }

        val bodyJson = JSONObject().apply {
            put("title", title.trim())
            put("description", description.trim())
            put("deviceInfo", deviceInfo)
            if (encodedScreenshots.isNotEmpty()) {
                val arr = JSONArray()
                encodedScreenshots.forEach { b64 ->
                    arr.put(JSONObject().apply {
                        put("base64", b64)
                        put("mime", "image/jpeg")
                    })
                }
                put("screenshots", arr)
            }
        }

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(BUG_REPORT_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            conn.outputStream.use { out ->
                out.write(bodyJson.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val parsed = runCatching { JSONObject(text) }.getOrNull()
            if (code in 200..299 && parsed?.optBoolean("ok", true) == true) {
                val number = parsed?.optInt("issueNumber", -1)?.takeIf { it > 0 }
                val url = parsed?.optString("issueUrl")?.takeIf { it.isNotBlank() }
                ReportResult.Success(number, url)
            } else {
                val err = parsed?.optString("error")?.takeIf { it.isNotBlank() } ?: "HTTP $code"
                ReportResult.Failure(err)
            }
        } catch (e: Exception) {
            ReportResult.Failure(
                e.localizedMessage ?: if (english) "Network error." else "Błąd połączenia."
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun encodeScreenshot(context: Context, uri: Uri): String? = runCatching {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val longest = max(w, h)
            if (longest > MAX_SCREENSHOT_DIM) {
                val ratio = MAX_SCREENSHOT_DIM.toFloat() / longest.toFloat()
                decoder.setTargetSize(
                    (w * ratio).roundToInt().coerceAtLeast(1),
                    (h * ratio).roundToInt().coerceAtLeast(1)
                )
            }
        }
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
        bitmap.recycle()
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}
