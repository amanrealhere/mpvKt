package live.mehiz.mpvkt.ui.player.controls.components.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import live.mehiz.mpvkt.R
import live.mehiz.mpvkt.ui.player.isDirectHttpUrl
import live.mehiz.mpvkt.ui.theme.spacing

@Composable
fun AddTrackFromUrlDialog(
  title: String,
  onDismissRequest: () -> Unit,
  onAdd: (String) -> Unit,
) {
  var url by remember { mutableStateOf("") }
  val isValid = isDirectHttpUrl(url)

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
        )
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
