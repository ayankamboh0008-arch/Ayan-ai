package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.data.local.GenerationEntity
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlaybackState(
  val generationId: Long? = null,
  val title: String = "",
  val voiceName: String = "",
  val languageName: String = "",
  val filePath: String = "",
  val isPlaying: Boolean = false,
  val currentPositionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
  val volume: Float = 1.0f,
  val errorMessage: String? = null,
)

class AudioPlayerManager(private val scope: CoroutineScope) {
  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var tickerJob: Job? = null

  fun loadAndPlay(generation: GenerationEntity) {
    val file = File(generation.audioFilePath)
    if (!file.exists() || file.length() <= 44L) {
      _state.update {
        it.copy(
          generationId = generation.id,
          title = generation.title,
          voiceName = generation.voiceName,
          languageName = generation.languageName,
          filePath = generation.audioFilePath,
          isPlaying = false,
          errorMessage = "Audio file not found on disk. Re-generate this speech track.",
        )
      }
      return
    }

    releasePlayerOnly()
    val currentSpeed = _state.value.playbackSpeed
    val currentVol = _state.value.volume

    try {
      val player = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build(),
        )
        setDataSource(file.absolutePath)
        prepare()
        setVolume(currentVol, currentVol)
        runCatching {
          playbackParams = PlaybackParams().setSpeed(currentSpeed)
        }
        setOnCompletionListener {
          stopTicker()
          _state.update { prev ->
            prev.copy(isPlaying = false, currentPositionMs = prev.durationMs)
          }
        }
        setOnErrorListener { _, what, extra ->
          stopTicker()
          _state.update { prev ->
            prev.copy(
              isPlaying = false,
              errorMessage = "Playback error ($what / $extra).",
            )
          }
          true
        }
        start()
      }

      mediaPlayer = player
      val realDuration = player.duration.toLong().coerceAtLeast(generation.durationMs)
      _state.value = AudioPlaybackState(
        generationId = generation.id,
        title = generation.title,
        voiceName = generation.voiceName,
        languageName = generation.languageName,
        filePath = file.absolutePath,
        isPlaying = true,
        currentPositionMs = 0L,
        durationMs = realDuration,
        playbackSpeed = currentSpeed,
        volume = currentVol,
        errorMessage = null,
      )
      startTicker()
    } catch (e: Exception) {
      _state.update {
        it.copy(
          isPlaying = false,
          errorMessage = e.localizedMessage ?: "Failed to start audio playback.",
        )
      }
    }
  }

  fun togglePlayPause() {
    val player = mediaPlayer ?: return
    if (player.isPlaying) {
      player.pause()
      stopTicker()
      _state.update { it.copy(isPlaying = false) }
    } else {
      if (_state.value.currentPositionMs >= _state.value.durationMs && _state.value.durationMs > 0L) {
        player.seekTo(0)
      }
      runCatching {
        player.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
      }
      player.start()
      _state.update { it.copy(isPlaying = true, errorMessage = null) }
      startTicker()
    }
  }

  fun seekTo(positionMs: Long) {
    val player = mediaPlayer ?: return
    val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
    player.seekTo(clamped.toInt())
    _state.update { it.copy(currentPositionMs = clamped) }
  }

  fun setPlaybackSpeed(speed: Float) {
    val clamped = speed.coerceIn(0.5f, 2.0f)
    _state.update { it.copy(playbackSpeed = clamped) }
    val player = mediaPlayer ?: return
    runCatching {
      val wasPlaying = player.isPlaying
      player.playbackParams = PlaybackParams().setSpeed(clamped)
      if (!wasPlaying && player.isPlaying) {
        player.pause()
      }
    }
  }

  fun setVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    _state.update { it.copy(volume = clamped) }
    mediaPlayer?.setVolume(clamped, clamped)
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob = scope.launch(Dispatchers.Main) {
      while (isActive) {
        val player = mediaPlayer
        if (player != null && player.isPlaying) {
          _state.update {
            it.copy(
              currentPositionMs = player.currentPosition.toLong(),
              durationMs = player.duration.toLong().coerceAtLeast(it.durationMs),
            )
          }
        }
        delay(120L)
      }
    }
  }

  private fun stopTicker() {
    tickerJob?.cancel()
    tickerJob = null
  }

  private fun releasePlayerOnly() {
    stopTicker()
    runCatching {
      mediaPlayer?.stop()
    }
    runCatching {
      mediaPlayer?.release()
    }
    mediaPlayer = null
  }

  fun stopAndClear() {
    releasePlayerOnly()
    _state.value = AudioPlaybackState(
      playbackSpeed = _state.value.playbackSpeed,
      volume = _state.value.volume,
    )
  }

  fun release() {
    releasePlayerOnly()
  }
}
