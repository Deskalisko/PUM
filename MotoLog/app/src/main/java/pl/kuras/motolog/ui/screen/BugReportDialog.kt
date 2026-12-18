package pl.kuras.motolog.ui.screen

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import pl.kuras.motolog.ui.feedback.BugReporter
import pl.kuras.motolog.ui.i18n.AppLanguage
import pl.kuras.motolog.ui.i18n.LocalAppLanguage
import pl.kuras.motolog.ui.i18n.tr

@Composable
fun BugReportDialog(
    onDismiss: () -> Unit,
    onResultMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEn = LocalAppLanguage.current == AppLanguage.EN

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var screenshotUriStrings by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    val screenshotUris = remember(screenshotUriStrings) { screenshotUriStrings.map(Uri::parse) }
    var sending by remember { mutableStateOf(false) }
    var pendingRemoveScreenshotIndex by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val noGalleryMsg = tr("Brak aplikacji galerii na urządzeniu.", "No gallery app found on device.")
    val descRequiredErr = tr("Opisz problem przed wysłaniem.", "Please describe the issue before sending.")
    val sentPrefix = tr("Zgłoszenie wysłane", "Report sent")

    val pickScreenshots = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(BugReporter.MAX_SCREENSHOTS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            screenshotUriStrings = (screenshotUriStrings + uris.map(Uri::toString)).distinct().take(BugReporter.MAX_SCREENSHOTS)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text(tr("Zgłoś problem", "Report a problem")) },
        text = {
            Column(Modifier.imePadding().verticalScroll(rememberScrollState())) {
                val fieldColors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Temat · opcjonalnie", "Subject · optional")) },
                    singleLine = true,
                    enabled = !sending,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = { Text(tr("Opis problemu", "Problem description")) },
                    placeholder = { Text(tr("Co poszło nie tak i jak to odtworzyć?", "What went wrong and how to reproduce it?")) },
                    minLines = 3,
                    maxLines = 6,
                    enabled = !sending,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                screenshotUris.forEachIndexed { index, uri ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = tr("Wybrany zrzut ekranu", "Selected screenshot"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(56.dp).clip(MaterialTheme.shapes.small)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                tr("Zrzut ekranu ${index + 1}", "Screenshot ${index + 1}"),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(
                            onClick = { pendingRemoveScreenshotIndex = index },
                            enabled = !sending,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(tr("Usuń", "Remove"))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (screenshotUris.size < BugReporter.MAX_SCREENSHOTS) {
                    OutlinedButton(
                        onClick = {
                            try {
                                pickScreenshots.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            } catch (_: ActivityNotFoundException) {
                                error = noGalleryMsg
                            }
                        },
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val countLabel = " (${screenshotUris.size}/${BugReporter.MAX_SCREENSHOTS})"
                        Text(
                            if (screenshotUris.isEmpty()) tr("Dodaj zrzuty ekranu", "Add screenshots") + countLabel
                            else tr("Dodaj drugi zrzut", "Add second screenshot") + countLabel
                        )
                    }
                }
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (description.isBlank()) {
                        error = descRequiredErr
                        return@TextButton
                    }
                    sending = true
                    error = null
                    scope.launch {
                        when (val res = BugReporter.send(context, title, description, screenshotUris, isEn)) {
                            is BugReporter.ReportResult.Success -> {
                                val suffix = res.issueNumber?.let { " (#$it)" }.orEmpty()
                                sending = false
                                onDismiss()
                                onResultMessage(sentPrefix + suffix)
                            }
                            is BugReporter.ReportResult.Failure -> {
                                sending = false
                                error = res.reason
                            }
                        }
                    }
                },
                enabled = !sending
            ) {
                if (sending) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(tr("Wyślij", "Send"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !sending) {
                Text(tr("Anuluj", "Cancel"))
            }
        }
    )

    val removeIdx = pendingRemoveScreenshotIndex
    if (removeIdx != null && removeIdx in screenshotUris.indices) {
        AlertDialog(
            onDismissRequest = { pendingRemoveScreenshotIndex = null },
            title = { Text(tr("Usunąć zrzut ekranu?", "Remove screenshot?")) },
            text = {
                Text(
                    tr(
                        "Ten załącznik nie zostanie wysłany ze zgłoszeniem.",
                        "This attachment will not be sent with the report."
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        screenshotUriStrings = screenshotUriStrings.filterIndexed { i, _ -> i != removeIdx }
                        pendingRemoveScreenshotIndex = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(tr("Usuń", "Remove"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoveScreenshotIndex = null }) {
                    Text(tr("Anuluj", "Cancel"))
                }
            }
        )
    }
}
