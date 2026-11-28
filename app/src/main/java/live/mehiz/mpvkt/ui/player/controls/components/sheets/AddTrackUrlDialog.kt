package live.mehiz.mpvkt.ui.player.controls.components.sheets

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import live.mehiz.mpvkt.R

@Composable
fun AddTrackUrlDialog(
  onAdd: (String) -> Unit,
  onDismissRequest: () -> Unit,
) {
  var url by remember { mutableStateOf("") }
  val trimmedUrl = url.trim()

  AlertDialog(
    onDismissRequest = onDismissRequest,
    title = { Text(stringResource(R.string.player_sheets_add_track_url)) },
    text = {
      OutlinedTextField(
        value = url,
        onValueChange = { url = it },
        label = { Text(stringResource(R.string.player_sheets_track_url_hint)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
      )
    },
    confirmButton = {
      TextButton(
        onClick = { onAdd(trimmedUrl) },
        enabled = trimmedUrl.isNotEmpty(),
      ) {
        Text(stringResource(android.R.string.ok))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismissRequest) {
        Text(stringResource(android.R.string.cancel))
      }
    },
  )
}
