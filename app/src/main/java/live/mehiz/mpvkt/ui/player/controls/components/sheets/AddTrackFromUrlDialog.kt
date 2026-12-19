package live.mehiz.mpvkt.ui.player.controls.components.sheets

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import live.mehiz.mpvkt.R
import live.mehiz.mpvkt.ui.player.isDirectHttpUrl
import live.mehiz.mpvkt.ui.player.shortenedTrackUrl
import live.mehiz.mpvkt.ui.player.trackUrlDisplayName
import live.mehiz.mpvkt.ui.theme.spacing

@Composable
fun AddTrackFromUrlDialog(
  title: String,
  onDismissRequest: () -> Unit,
  onAdd: (String) -> Unit,
) {
  var url by remember { mutableStateOf("") }
  val isValid = isDirectHttpUrl(url)
  val context = LocalContext.current
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = { Text(title) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        Text(stringResource(R.string.player_sheets_track_url_description))
        OutlinedTextField(
          value = url,
          onValueChange = { url = it },
          label = { Text(stringResource(R.string.player_sheets_track_url_label)) },
          placeholder = { Text(stringResource(R.string.player_sheets_track_url_placeholder)) },
          singleLine = true,
          isError = url.isNotBlank() && !isValid,
          supportingText = {
            if (url.isNotBlank() && !isValid) {
              Text(stringResource(R.string.player_sheets_track_url_invalid))
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
          trailingIcon = {
            IconButton(
              onClick = {
                val clip = clipboard.primaryClip
                if (clip != null && clip.itemCount > 0) {
                  url = clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
                }
              },
              enabled = clipboard.hasPrimaryClip(),
            ) {
              Icon(
                Icons.Default.ContentPaste,
                contentDescription = stringResource(R.string.player_sheets_track_url_paste),
              )
            }
          },
        )
        if (isValid) {
          Text(
            stringResource(R.string.player_sheets_track_url_tag, trackUrlDisplayName(url)),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            shortenedTrackUrl(url),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onAdd(url.trim()) },
        enabled = isValid,
      ) {
        Text(stringResource(R.string.generic_add))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismissRequest) {
        Text(stringResource(R.string.generic_cancel))
      }
    },
  )
}
