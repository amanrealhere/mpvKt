package live.mehiz.mpvkt.ui.player.controls

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import live.mehiz.mpvkt.R
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.update
import live.mehiz.mpvkt.ui.player.Panels
import live.mehiz.mpvkt.ui.player.PlayerViewModel
import live.mehiz.mpvkt.ui.player.Sheets
import live.mehiz.mpvkt.ui.player.controls.components.sheets.AddTrackUrlDialog
import live.mehiz.mpvkt.ui.player.controls.components.sheets.AudioTracksSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.ChaptersSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.DecodersSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.MoreSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.PlaybackSpeedSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.SubtitlesSheet
import org.koin.compose.koinInject

@Composable
fun PlayerSheets() {
  val viewModel = koinInject<PlayerViewModel>()
  val subtitles by viewModel.subtitleTracks.collectAsState()
  val selectedSubs by viewModel.selectedSubtitles.collectAsState()
  val audioTracks by viewModel.audioTracks.collectAsState()
  val selectedAudio by viewModel.selectedAudio.collectAsState()
  val sheetShown by viewModel.sheetShown.collectAsState()
  val onDismissRequest: () -> Unit = {
    viewModel.sheetShown.update { Sheets.None }
    viewModel.showControls()
  }

  when (sheetShown) {
    Sheets.None -> {}
    Sheets.SubtitleTracks -> {
      var showSubtitleUrlDialog by remember { mutableStateOf(false) }

      if (showSubtitleUrlDialog) {
        AddTrackUrlDialog(
          title = stringResource(R.string.player_sheets_add_track_url),
          onAdd = { url ->
            viewModel.addSubtitleFromUrl(url)
            showSubtitleUrlDialog = false
          },
          onDismissRequest = { showSubtitleUrlDialog = false },
        )
      }

      val subtitlesPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
      ) {
        if (it == null) return@rememberLauncherForActivityResult
        viewModel.addSubtitle(it)
      }
      SubtitlesSheet(
        tracks = subtitles.toImmutableList(),
        selectedTracks = selectedSubs.toList().toImmutableList(),
        onSelect = { viewModel.selectSub(it) },
        onAddSubtitle = { subtitlesPicker.launch(arrayOf("*/*")) },
        onAddSubtitleFromUrl = { showSubtitleUrlDialog = true },
        onOpenSubtitleSettings = {
          viewModel.panelShown.update { Panels.SubtitleSettings }
          onDismissRequest()
        },
        onOpenSubtitleDelay = {
          viewModel.panelShown.update { Panels.SubtitleDelay }
          onDismissRequest()
        },
        onDismissRequest = onDismissRequest,
      )
    }

    Sheets.AudioTracks -> {
      var showAudioUrlDialog by remember { mutableStateOf(false) }

      if (showAudioUrlDialog) {
        AddTrackUrlDialog(
          title = stringResource(R.string.player_sheets_add_track_url),
          onAdd = { url ->
            viewModel.addAudioFromUrl(url)
            showAudioUrlDialog = false
          },
          onDismissRequest = { showAudioUrlDialog = false },
        )
      }

      val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
      ) {
        if (it == null) return@rememberLauncherForActivityResult
        viewModel.addAudio(it)
      }
      AudioTracksSheet(
        audioTracks.toImmutableList(),
        selectedAudio,
        { viewModel.selectAudio(it) },
        { audioPicker.launch(arrayOf("*/*")) },
        onAddAudioTrackFromUrl = { showAudioUrlDialog = true },
        onOpenDelayPanel = {
          viewModel.panelShown.update { Panels.AudioDelay }
          onDismissRequest()
        },
        onDismissRequest,
      )
    }

    Sheets.Chapters -> {
      val chapter by viewModel.currentChapter.collectAsState()
      ChaptersSheet(
        viewModel.chapters.toImmutableList(),
        currentChapter = chapter ?: viewModel.chapters[0],
        onClick = {
          viewModel.selectChapter(viewModel.chapters.indexOf(it))
          onDismissRequest()
          viewModel.unpause()
        },
        onDismissRequest,
      )
    }

    Sheets.Decoders -> {
      val currentDecoder by viewModel.currentDecoder.collectAsState()
      DecodersSheet(
        selectedDecoder = currentDecoder,
        onSelect = { viewModel.updateDecoder(it) },
        onDismissRequest,
      )
    }

    Sheets.More -> {
      MoreSheet(
        onDismissRequest,
        onEnterFiltersPanel = {
          viewModel.panelShown.update { Panels.VideoFilters }
          onDismissRequest()
        }
      )
    }

    Sheets.PlaybackSpeed -> {
      PlaybackSpeedSheet(onDismissRequest = onDismissRequest)
    }
  }
}
