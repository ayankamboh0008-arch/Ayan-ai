package com.example.audio

import com.example.model.LanguageOption
import com.example.model.SampleScript
import com.example.model.VoiceCatalog
import com.example.model.VoicePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CloudAiStatus(
  val isConfigured: Boolean,
  val title: String,
  val message: String,
)

interface AiVoiceRepository {
  val status: StateFlow<CloudAiStatus>

  suspend fun synthesizeCloudSpeech(
    text: String,
    language: LanguageOption,
    voice: VoicePreset,
    speed: Float,
    pitch: Float,
  ): Result<SynthesizedAudioResult>

  fun getSampleScripts(): List<SampleScript>
}

/**
 * Placeholder Cloud AI implementation used when Firebase setup is declined.
 * Never fabricates fake audio or pretends Cloud TTS is connected.
 */
class UnconfiguredFirebaseAiVoiceRepository : AiVoiceRepository {
  private val _status = MutableStateFlow(
    CloudAiStatus(
      isConfigured = false,
      title = "Cloud AI Speech Requires Firebase",
      message = "Firebase AI Logic is not configured because Firebase setup was declined. Enable Firebase in AI Studio to connect Cloud Gemini Neural Voices, or switch to the Device TTS Engine for real local WAV synthesis.",
    ),
  )
  override val status: StateFlow<CloudAiStatus> = _status.asStateFlow()

  override suspend fun synthesizeCloudSpeech(
    text: String,
    language: LanguageOption,
    voice: VoicePreset,
    speed: Float,
    pitch: Float,
  ): Result<SynthesizedAudioResult> {
    return Result.failure(
      IllegalStateException(
        "Cloud AI Speech requires Firebase AI Logic, which is not enabled. Please enable Firebase or switch to Device TTS Engine.",
      ),
    )
  }

  override fun getSampleScripts(): List<SampleScript> = VoiceCatalog.sampleScripts
}
