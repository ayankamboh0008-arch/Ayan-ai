package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.CloudAiStatus
import com.example.audio.LanguageSupportStatus
import com.example.audio.TtsEngineState
import com.example.data.local.UserEntity
import com.example.model.LanguageOption
import com.example.model.SampleScript
import com.example.model.SubscriptionPlan
import com.example.model.TtsEngineMode
import com.example.model.VoiceCatalog
import com.example.model.VoicePreset
import com.example.model.VoiceStyle
import com.example.ui.components.CloudAiConfigurationBanner
import com.example.ui.components.GradientActionButton
import com.example.ui.components.HeroStudioBanner
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.VioletPrimary
import java.util.Locale

@Composable
fun StudioScreen(
  user: UserEntity,
  studioState: com.example.ui.viewmodel.StudioUiState,
  cloudAiStatus: CloudAiStatus,
  ttsEngineState: TtsEngineState,
  sampleScripts: List<SampleScript>,
  checkLanguageStatus: (String) -> LanguageSupportStatus,
  onEngineModeChange: (TtsEngineMode) -> Unit,
  onTitleChange: (String) -> Unit,
  onScriptTextChange: (String) -> Unit,
  onApplySample: (SampleScript) -> Unit,
  onSelectLanguage: (LanguageOption) -> Unit,
  onSelectVoice: (VoicePreset) -> Unit,
  onPreviewVoice: (VoicePreset) -> Unit,
  onSelectStyle: (VoiceStyle) -> Unit,
  onSpeedChange: (Float) -> Unit,
  onPitchChange: (Float) -> Unit,
  onVolumeChange: (Float) -> Unit,
  onGenerateSpeech: () -> Unit,
) {
  val plan = SubscriptionPlan.fromId(user.planId)
  val remainingCredits = (user.monthlyCreditsLimit - user.creditsUsed).coerceAtLeast(0)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    val isWide = maxWidth >= 780.dp

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
      HeroStudioBanner(
        userName = user.fullName,
        planName = plan.displayName,
        remainingCredits = remainingCredits,
      )

      // Engine Selector & Configuration Notice
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = VioletPrimary,
              )
              Text("Speech Engine", style = MaterialTheme.typography.titleMedium)
            }
            EngineHealthPill(ttsEngineState = ttsEngineState, mode = studioState.engineMode)
          }

          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TtsEngineMode.entries.forEachIndexed { index, mode ->
              SegmentedButton(
                selected = studioState.engineMode == mode,
                onClick = { onEngineModeChange(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, TtsEngineMode.entries.size),
                modifier = Modifier.testTag("engine_mode_${mode.name.lowercase()}"),
              ) {
                Text(
                  text = if (mode == TtsEngineMode.DEVICE_TTS) "Device TTS (WAV)" else "Cloud AI (Firebase)",
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          if (studioState.engineMode == TtsEngineMode.CLOUD_AI || !cloudAiStatus.isConfigured) {
            CloudAiConfigurationBanner(
              status = cloudAiStatus,
              onSwitchToDeviceTts = if (studioState.engineMode == TtsEngineMode.CLOUD_AI) {
                { onEngineModeChange(TtsEngineMode.DEVICE_TTS) }
              } else {
                null
              },
            )
          }
        }
      }

      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            EditorCard(
              studioState = studioState,
              plan = plan,
              sampleScripts = sampleScripts,
              onTitleChange = onTitleChange,
              onScriptTextChange = onScriptTextChange,
              onApplySample = onApplySample,
            )
          }
          Column(
            modifier = Modifier.weight(0.9f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            VoiceAndControlsCard(
              studioState = studioState,
              checkLanguageStatus = checkLanguageStatus,
              onSelectLanguage = onSelectLanguage,
              onSelectVoice = onSelectVoice,
              onPreviewVoice = onPreviewVoice,
              onSelectStyle = onSelectStyle,
              onSpeedChange = onSpeedChange,
              onPitchChange = onPitchChange,
              onVolumeChange = onVolumeChange,
            )
            GenerateCard(
              studioState = studioState,
              cloudConfigured = cloudAiStatus.isConfigured,
              onGenerateSpeech = onGenerateSpeech,
            )
          }
        }
      } else {
        EditorCard(
          studioState = studioState,
          plan = plan,
          sampleScripts = sampleScripts,
          onTitleChange = onTitleChange,
          onScriptTextChange = onScriptTextChange,
          onApplySample = onApplySample,
        )
        VoiceAndControlsCard(
          studioState = studioState,
          checkLanguageStatus = checkLanguageStatus,
          onSelectLanguage = onSelectLanguage,
          onSelectVoice = onSelectVoice,
          onPreviewVoice = onPreviewVoice,
          onSelectStyle = onSelectStyle,
          onSpeedChange = onSpeedChange,
          onPitchChange = onPitchChange,
          onVolumeChange = onVolumeChange,
        )
        GenerateCard(
          studioState = studioState,
          cloudConfigured = cloudAiStatus.isConfigured,
          onGenerateSpeech = onGenerateSpeech,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun EngineHealthPill(
  ttsEngineState: TtsEngineState,
  mode: TtsEngineMode,
) {
  val (label, isOk) = when {
    mode == TtsEngineMode.CLOUD_AI -> "Not Configured" to false
    ttsEngineState is TtsEngineState.Ready -> "Engine Ready" to true
    ttsEngineState is TtsEngineState.Initializing -> "Starting..." to true
    else -> "Unavailable" to false
  }
  Surface(
    color = if (isOk) EmeraldSoft else MaterialTheme.colorScheme.errorContainer,
    shape = RoundedCornerShape(50.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.CloudOff,
        contentDescription = null,
        tint = if (isOk) EmeraldSuccess else MaterialTheme.colorScheme.error,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (isOk) EmeraldSuccess else MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
private fun EditorCard(
  studioState: com.example.ui.viewmodel.StudioUiState,
  plan: SubscriptionPlan,
  sampleScripts: List<SampleScript>,
  onTitleChange: (String) -> Unit,
  onScriptTextChange: (String) -> Unit,
  onApplySample: (SampleScript) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Text-to-Speech Script", style = MaterialTheme.typography.titleMedium)
        if (studioState.scriptText.isNotEmpty()) {
          IconButton(
            onClick = { onScriptTextChange("") },
            modifier = Modifier
              .size(40.dp)
              .testTag("clear_script_button"),
          ) {
            Icon(Icons.Rounded.Clear, contentDescription = "Clear script text")
          }
        }
      }

      // Clearly labeled Sample Preview scripts
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = VioletPrimary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "Sample Templates (AI rewrite requires Firebase)",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        sampleScripts.forEach { sample ->
          AssistChip(
            onClick = { onApplySample(sample) },
            label = { Text(sample.title) },
            modifier = Modifier.testTag("sample_script_${sample.languageCode}"),
          )
        }
      }

      OutlinedTextField(
        value = studioState.title,
        onValueChange = onTitleChange,
        label = { Text("Track Title (Optional)") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("studio_title_input"),
      )

      OutlinedTextField(
        value = studioState.scriptText,
        onValueChange = onScriptTextChange,
        label = { Text("Write or paste your script here...") },
        minLines = 6,
        maxLines = 12,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("studio_script_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${formatCompactNumber(studioState.characterCount)} / ${formatCompactNumber(plan.maxCharsPerRequest)} chars",
          style = MaterialTheme.typography.labelSmall,
          color = if (studioState.characterCount > plan.maxCharsPerRequest) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          modifier = Modifier.testTag("studio_char_count"),
        )
        Text(
          text = "${formatCompactNumber(studioState.wordCount)} words • ~${studioState.characterCount} credits",
          style = MaterialTheme.typography.labelSmall,
          color = VioletPrimary,
          modifier = Modifier.testTag("studio_word_count"),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceAndControlsCard(
  studioState: com.example.ui.viewmodel.StudioUiState,
  checkLanguageStatus: (String) -> LanguageSupportStatus,
  onSelectLanguage: (LanguageOption) -> Unit,
  onSelectVoice: (VoicePreset) -> Unit,
  onPreviewVoice: (VoicePreset) -> Unit,
  onSelectStyle: (VoiceStyle) -> Unit,
  onSpeedChange: (Float) -> Unit,
  onPitchChange: (Float) -> Unit,
  onVolumeChange: (Float) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Language selector
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.Language, contentDescription = null, tint = VioletPrimary)
        Text("Language", style = MaterialTheme.typography.titleMedium)
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        VoiceCatalog.languages.forEach { lang ->
          val status = checkLanguageStatus(lang.bcp47Tag)
          val selected = studioState.selectedLanguage.code == lang.code
          FilterChip(
            selected = selected,
            onClick = { onSelectLanguage(lang) },
            label = {
              Text("${lang.name} (${status.label})")
            },
            modifier = Modifier.testTag("lang_chip_${lang.code}"),
          )
        }
      }

      // Voices selector + preview
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = VioletPrimary)
        Text("AI Voice Persona", style = MaterialTheme.typography.titleMedium)
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VoiceCatalog.voices.forEach { voice ->
          val isSelected = studioState.selectedVoice.id == voice.id
          Surface(
            onClick = { onSelectVoice(voice) },
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            },
            border = BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) VioletPrimary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("voice_card_${voice.id}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = voice.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surface,
                  ) {
                    Text(
                      text = "${voice.gender.label} • ${voice.style.label}",
                      style = MaterialTheme.typography.labelSmall,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                Text(
                  text = voice.tagline,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OutlinedButton(
                onClick = { onPreviewVoice(voice) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .height(40.dp)
                  .testTag("preview_voice_${voice.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayCircle,
                  contentDescription = "Preview ${voice.name}",
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Preview", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      if (!studioState.previewMessage.isNullOrBlank()) {
        Text(
          text = studioState.previewMessage,
          style = MaterialTheme.typography.bodySmall,
          color = VioletPrimary,
        )
      }

      // Voice Style & Sliders
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.Tune, contentDescription = null, tint = VioletPrimary)
        Text("Voice Controls", style = MaterialTheme.typography.titleMedium)
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        VoiceStyle.entries.forEach { style ->
          FilterChip(
            selected = studioState.selectedStyle == style,
            onClick = { onSelectStyle(style) },
            label = { Text(style.label) },
            modifier = Modifier.testTag("style_chip_${style.name.lowercase()}"),
          )
        }
      }

      SliderRow(
        label = "Speaking Speed",
        valueText = String.format(Locale.US, "%.2fx", studioState.speed),
        value = studioState.speed,
        valueRange = 0.5f..2.0f,
        onValueChange = onSpeedChange,
        testTag = "slider_speed",
      )

      SliderRow(
        label = "Pitch",
        valueText = String.format(Locale.US, "%.2fx", studioState.pitch),
        value = studioState.pitch,
        valueRange = 0.6f..1.6f,
        onValueChange = onPitchChange,
        testTag = "slider_pitch",
      )

      SliderRow(
        label = "Volume",
        valueText = "${(studioState.volume * 100).toInt()}%",
        value = studioState.volume,
        valueRange = 0.1f..1.0f,
        onValueChange = onVolumeChange,
        testTag = "slider_volume",
      )
    }
  }
}

@Composable
private fun SliderRow(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium)
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelSmall,
        color = VioletPrimary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      modifier = Modifier
        .fillMaxWidth()
        .testTag(testTag),
    )
  }
}

@Composable
private fun GenerateCard(
  studioState: com.example.ui.viewmodel.StudioUiState,
  cloudConfigured: Boolean,
  onGenerateSpeech: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (!studioState.errorMessage.isNullOrBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = studioState.errorMessage,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.padding(14.dp),
        )
      }
    }

    if (!studioState.successMessage.isNullOrBlank()) {
      Surface(
        color = EmeraldSoft,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = EmeraldSuccess,
          )
          Text(
            text = studioState.successMessage,
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldSuccess,
          )
        }
      }
    }

    val canUseSelectedEngine = studioState.engineMode == TtsEngineMode.DEVICE_TTS || cloudConfigured
    GradientActionButton(
      text = if (studioState.engineMode == TtsEngineMode.CLOUD_AI && !cloudConfigured) {
        "Connect Firebase for Cloud Speech"
      } else {
        "Generate Speech Audio"
      },
      onClick = onGenerateSpeech,
      enabled = studioState.scriptText.isNotBlank() && canUseSelectedEngine,
      isLoading = studioState.isGenerating,
      testTag = "generate_speech_button",
      modifier = Modifier.fillMaxWidth(),
    )
  }
}
