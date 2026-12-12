package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.CloudAiStatus
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PurpleAccentGradient
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.WhitePure
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDurationMs(durationMs: Long): String {
  val totalSec = (durationMs.coerceAtLeast(0L) / 1000L)
  val mins = totalSec / 60L
  val secs = totalSec % 60L
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatCompactNumber(value: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

fun formatTimestamp(timestampMs: Long): String {
  val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.US)
  return sdf.format(Date(timestampMs))
}

@Composable
fun GradientActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isLoading: Boolean = false,
  testTag: String = "gradient_action_button",
) {
  Button(
    onClick = onClick,
    enabled = enabled && !isLoading,
    contentPadding = PaddingValues(0.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = Color.Transparent,
      disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    ),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier
      .height(52.dp)
      .testTag(testTag),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          brush = if (enabled && !isLoading) {
            PurpleAccentGradient
          } else {
            Brush.linearGradient(
              listOf(
                MaterialTheme.colorScheme.outline,
                MaterialTheme.colorScheme.outline,
              ),
            )
          },
          shape = RoundedCornerShape(14.dp),
        )
        .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (isLoading) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = WhitePure,
            strokeWidth = 2.dp,
          )
          Text(
            text = "Synthesizing Audio...",
            style = MaterialTheme.typography.labelLarge,
            color = WhitePure,
          )
        }
      } else {
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          color = if (enabled) WhitePure else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun HeroStudioBanner(
  userName: String,
  planName: String,
  remainingCredits: Int,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = NavyDeep),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_studio),
        contentDescription = "Ayan AI soundwave studio backdrop",
        contentScale = ContentScale.Crop,
        alpha = 0.42f,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                NavyDeep.copy(alpha = 0.92f),
                NavySurface.copy(alpha = 0.72f),
                IndigoAccent.copy(alpha = 0.35f),
              ),
            ),
          ),
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_ayan_emblem),
              contentDescription = "Ayan AI emblem",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape),
            )
            Column {
              Text(
                text = "Ayan AI Studio",
                style = MaterialTheme.typography.titleMedium,
                color = WhitePure,
              )
              Text(
                text = "Welcome back, $userName",
                style = MaterialTheme.typography.bodySmall,
                color = WhitePure.copy(alpha = 0.78f),
              )
            }
          }
          Surface(
            color = VioletPrimary.copy(alpha = 0.28f),
            shape = RoundedCornerShape(50.dp),
            border = BorderStroke(1.dp, VioletGlow.copy(alpha = 0.55f)),
          ) {
            Text(
              text = planName,
              style = MaterialTheme.typography.labelSmall,
              color = WhitePure,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Realistic multi-language speech synthesis",
            style = MaterialTheme.typography.bodyMedium,
            color = WhitePure.copy(alpha = 0.88f),
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            color = WhitePure.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "${formatCompactNumber(remainingCredits)} credits left",
              style = MaterialTheme.typography.labelSmall,
              color = CyanAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun CloudAiConfigurationBanner(
  status: CloudAiStatus,
  onSwitchToDeviceTts: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = AmberSoft.copy(alpha = 0.35f),
    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.WarningAmber,
          contentDescription = "Configuration required",
          tint = AmberWarning,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = status.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = status.message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (onSwitchToDeviceTts != null) {
        OutlinedButton(
          onClick = onSwitchToDeviceTts,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .height(40.dp)
            .testTag("switch_device_tts_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Use Device TTS Engine (Real Audio)")
        }
      }
    }
  }
}

@Composable
fun AnimatedWaveformIndicator(
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "waveform")
  val bar1 by transition.animateFloat(
    initialValue = 0.25f,
    targetValue = if (isActive) 1.0f else 0.25f,
    animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
    label = "bar1",
  )
  val bar2 by transition.animateFloat(
    initialValue = 0.45f,
    targetValue = if (isActive) 0.9f else 0.35f,
    animationSpec = infiniteRepeatable(tween(580), RepeatMode.Reverse),
    label = "bar2",
  )
  val bar3 by transition.animateFloat(
    initialValue = 0.3f,
    targetValue = if (isActive) 1.0f else 0.3f,
    animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse),
    label = "bar3",
  )
  val heights = listOf(bar1, bar2, bar3, bar2 * 0.8f)

  Row(
    modifier = modifier.height(20.dp),
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    heights.forEach { ratio ->
      Box(
        modifier = Modifier
          .width(3.5.dp)
          .height((18f * ratio).dp.coerceAtLeast(4.dp))
          .clip(RoundedCornerShape(2.dp))
          .background(if (isActive) VioletGlow else MaterialTheme.colorScheme.outline),
      )
    }
  }
}

@Composable
fun PersistentAudioPlayerBar(
  playbackState: AudioPlaybackState,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onCycleSpeed: (Float) -> Unit,
  onVolumeChange: (Float) -> Unit,
  onExportCurrent: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showVolume by remember { mutableStateOf(false) }
  val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 6.dp),
    shape = RoundedCornerShape(18.dp),
    color = NavyDeep,
    tonalElevation = 8.dp,
    shadowElevation = 8.dp,
    border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        FilledTonalIconButton(
          onClick = onTogglePlayPause,
          modifier = Modifier
            .size(48.dp)
            .testTag("player_play_pause_button"),
        ) {
          Icon(
            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (playbackState.isPlaying) "Pause audio" else "Play audio",
            tint = WhitePure,
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AnimatedWaveformIndicator(isActive = playbackState.isPlaying)
            Text(
              text = playbackState.title.ifBlank { "Generated Speech" },
              style = MaterialTheme.typography.titleSmall,
              color = WhitePure,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = "${playbackState.voiceName} • ${playbackState.languageName} • ${formatDurationMs(playbackState.currentPositionMs)} / ${formatDurationMs(playbackState.durationMs)}",
            style = MaterialTheme.typography.bodySmall,
            color = WhitePure.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = {
            val nextIdx = (speeds.indexOfFirst { kotlin.math.abs(it - playbackState.playbackSpeed) < 0.05f } + 1) % speeds.size
            onCycleSpeed(speeds[nextIdx])
          },
          modifier = Modifier
            .size(48.dp)
            .testTag("player_speed_button"),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Rounded.Speed,
              contentDescription = "Playback speed",
              tint = CyanAccent,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "${playbackState.playbackSpeed}x",
              style = MaterialTheme.typography.labelSmall,
              color = CyanAccent,
            )
          }
        }

        IconButton(
          onClick = { showVolume = !showVolume },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Toggle volume slider",
            tint = WhitePure.copy(alpha = 0.85f),
          )
        }

        IconButton(
          onClick = onExportCurrent,
          modifier = Modifier
            .size(48.dp)
            .testTag("player_download_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Download,
            contentDescription = "Download WAV audio",
            tint = VioletGlow,
          )
        }

        IconButton(
          onClick = onClose,
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close audio player",
            tint = WhitePure.copy(alpha = 0.65f),
          )
        }
      }

      val maxDuration = playbackState.durationMs.coerceAtLeast(1L).toFloat()
      Slider(
        value = playbackState.currentPositionMs.coerceIn(0L, playbackState.durationMs.coerceAtLeast(1L)).toFloat(),
        onValueChange = { onSeekTo(it.toLong()) },
        valueRange = 0f..maxDuration,
        colors = SliderDefaults.colors(
          thumbColor = VioletGlow,
          activeTrackColor = VioletPrimary,
          inactiveTrackColor = WhitePure.copy(alpha = 0.2f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(26.dp)
          .testTag("player_progress_slider"),
      )

      AnimatedVisibility(visible = showVolume) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Vol ${(playbackState.volume * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = WhitePure.copy(alpha = 0.8f),
          )
          Slider(
            value = playbackState.volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
              thumbColor = CyanAccent,
              activeTrackColor = CyanAccent,
              inactiveTrackColor = WhitePure.copy(alpha = 0.2f),
            ),
            modifier = Modifier
              .weight(1f)
              .height(26.dp),
          )
        }
      }

      if (!playbackState.errorMessage.isNullOrBlank()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = AmberWarning,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = playbackState.errorMessage,
            style = MaterialTheme.typography.bodySmall,
            color = AmberWarning,
          )
        }
      }
    }
  }
}
