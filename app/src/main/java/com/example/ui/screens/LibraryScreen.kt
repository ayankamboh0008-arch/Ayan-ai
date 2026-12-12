package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.local.GenerationEntity
import com.example.ui.components.AnimatedWaveformIndicator
import com.example.ui.components.formatDurationMs
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.VioletPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
  generations: List<GenerationEntity>,
  playbackState: AudioPlaybackState,
  onPlayOrPause: (GenerationEntity) -> Unit,
  onToggleSaved: (GenerationEntity) -> Unit,
  onExport: (GenerationEntity) -> Unit,
  onShare: (GenerationEntity) -> Unit,
  onDelete: (GenerationEntity) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var savedOnly by remember { mutableStateOf(false) }

  val filtered = remember(generations, searchQuery, savedOnly) {
    val q = searchQuery.trim().lowercase()
    generations.filter { item ->
      val matchesSaved = !savedOnly || item.isSaved
      val matchesQuery = q.isEmpty() ||
        item.title.lowercase().contains(q) ||
        item.inputText.lowercase().contains(q) ||
        item.voiceName.lowercase().contains(q) ||
        item.languageName.lowercase().contains(q)
      matchesSaved && matchesQuery
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "Audio History & Saved Files",
      style = MaterialTheme.typography.headlineMedium,
    )

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search by title, voice, language, or text...") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("library_search_input"),
    )

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      FilterChip(
        selected = !savedOnly,
        onClick = { savedOnly = false },
        label = { Text("All (${generations.size})") },
        modifier = Modifier.testTag("library_filter_all"),
      )
      FilterChip(
        selected = savedOnly,
        onClick = { savedOnly = true },
        label = { Text("Saved (${generations.count { it.isSaved }})") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Bookmark,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = Modifier.testTag("library_filter_saved"),
      )
    }

    if (filtered.isEmpty()) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_ayan_emblem),
            contentDescription = "Empty audio library",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape),
          )
          Text(
            text = if (savedOnly) "No Saved Audio Yet" else "No Voice Generations Yet",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = if (savedOnly) {
              "Bookmark your favorite voice generations to keep them organized here."
            } else {
              "Open the Studio tab, write a script, and synthesize your first real WAV audio track."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(filtered, key = { it.id }) { item ->
          val isActiveTrack = playbackState.generationId == item.id
          val isPlayingNow = isActiveTrack && playbackState.isPlaying

          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
              width = if (isActiveTrack) 1.5.dp else 1.dp,
              color = if (isActiveTrack) VioletPrimary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("generation_card_${item.id}"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                FilledTonalIconButton(
                  onClick = { onPlayOrPause(item) },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("play_generation_${item.id}"),
                ) {
                  Icon(
                    imageVector = if (isPlayingNow) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlayingNow) "Pause ${item.title}" else "Play ${item.title}",
                    tint = VioletPrimary,
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (isActiveTrack) {
                      AnimatedWaveformIndicator(isActive = isPlayingNow)
                    }
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.titleMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = "${formatDurationMs(item.durationMs)} • ${formatTimestamp(item.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                IconButton(
                  onClick = { onToggleSaved(item) },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("bookmark_generation_${item.id}"),
                ) {
                  Icon(
                    imageVector = if (item.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (item.isSaved) "Remove from saved" else "Save audio",
                    tint = if (item.isSaved) VioletPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Text(
                text = item.inputText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                MetaChip("${item.voiceName} (${item.voiceGender})")
                MetaChip(item.voiceStyle)
                MetaChip(item.languageName)
                MetaChip("${item.wordCount} words • ${item.characterCount} chars")
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                IconButton(
                  onClick = { onExport(item) },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("download_generation_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Save WAV to Downloads",
                    tint = VioletPrimary,
                  )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                  onClick = { onShare(item) },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("share_generation_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Share WAV file",
                  )
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                  onClick = { onDelete(item) },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_generation_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete generation",
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetaChip(label: String) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
