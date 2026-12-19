package live.mehiz.mpvkt.ui.player.controls

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.update
import live.mehiz.mpvkt.R
import live.mehiz.mpvkt.ui.player.Panels
import live.mehiz.mpvkt.ui.player.PlayerViewModel
import live.mehiz.mpvkt.ui.player.Sheets
import live.mehiz.mpvkt.ui.player.controls.components.sheets.AddTrackFromUrlDialog
import live.mehiz.mpvkt.ui.player.controls.components.sheets.AudioTracksSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.ChaptersSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.DecodersSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.MoreSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.PlaybackSpeedSheet
import live.mehiz.mpvkt.ui.player.controls.components.sheets.SubtitlesSheet
import org.koin.compose.koinInject

private enum class TrackUrlTarget {
  Audio,
  Subtitle,
}

@Composable
fun PlayerSheets() {
  val viewModel = koinInject<PlayerViewModel>()
  val subtitles by viewModel.subtitleTracks.collectAsState()
  val selectedSubs by viewModel.selectedSubtitles.collectAsState()
  val audioTracks by viewModel.audioTracks.collectAsState()
  val selectedAudio by viewModel.selectedAudio.collectAsState()
  val sheetShown by viewModel.sheetShown.collectAsState()
  var trackUrlTarget by remember { mutableStateOf<TrackUrlTarget?>(null) }
  val onDismissRequest: () -> Unit = {
    viewModel.sheetShown.update { Sheets.None }
    viewModel.showControls()
  }

  when (sheetShown) {
    Sheets.None -> {}
    Sheets.SubtitleTracks -> {
      var resumeAfterPicker by remember { mutableStateOf(false) }
      val subtitlesPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
      ) {
        if (it != null) {
          viewModel.addSubtitle(it, resumeAfterPicker)
        } else if (resumeAfterPicker) {
          viewModel.unpause()
        }
        resumeAfterPicker = false
      }
      SubtitlesSheet(
        tracks = subtitles.toImmutableList(),
        selectedTracks = selectedSubs.toList().toImmutableList(),
        onSelect = { viewModel.selectSub(it) },
        onAddSubtitle = {
          resumeAfterPicker = !viewModel.paused.value
          subtitlesPicker.launch(arrayOf("*/*"))
        },
        onAddSubtitleFromUrl = { trackUrlTarget = TrackUrlTarget.Subtitle },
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
      var resumeAfterPicker by remember { mutableStateOf(false) }
      val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
      ) {
        if (it != null) {
          viewModel.addAudio(it, resumeAfterPicker)
        } else if (resumeAfterPicker) {
          viewModel.unpause()
        }
        resumeAfterPicker = false
      }
      AudioTracksSheet(
        audioTracks.toImmutableList(),
        selectedAudio,
        { viewModel.selectAudio(it) },
        {
          resumeAfterPicker = !viewModel.paused.value
          audioPicker.launch(arrayOf("*/*"))
        },
        onAddAudioFromUrl = { trackUrlTarget = TrackUrlTarget.Audio },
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

  trackUrlTarget?.let { target ->
    ExternalTrackUrlDialog(
      target = target,
      viewModel = viewModel,
      onDismissRequest = { trackUrlTarget = null },
    )
  }
}

@Composable
private fun ExternalTrackUrlDialog(
  target: TrackUrlTarget,
  viewModel: PlayerViewModel,
  onDismissRequest: () -> Unit,
) {
  val titleRes = when (target) {
    TrackUrlTarget.Audio -> R.string.player_sheets_add_ext_audio_url
    TrackUrlTarget.Subtitle -> R.string.player_sheets_add_ext_sub_url
  }
  AddTrackFromUrlDialog(
    title = androidx.compose.ui.res.stringResource(titleRes),
    onDismissRequest = onDismissRequest,
    onAdd = { url ->
      when (target) {
        TrackUrlTarget.Audio -> viewModel.addAudioFromUrl(url)
        TrackUrlTarget.Subtitle -> viewModel.addSubtitleFromUrl(url)
      }
      onDismissRequest()
    },
  )
}
