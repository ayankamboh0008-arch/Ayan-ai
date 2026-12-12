package com.example.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.model.LanguageOption
import com.example.model.VoiceCatalog
import com.example.model.VoiceGender
import com.example.model.VoicePreset
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

sealed interface TtsEngineState {
  data object Initializing : TtsEngineState
  data class Ready(
    val engineName: String,
    val availableLanguageCodes: Set<String>,
    val voiceCount: Int,
  ) : TtsEngineState

  data class Error(val message: String) : TtsEngineState
}

enum class LanguageSupportStatus(val label: String) {
  AVAILABLE("Ready"),
  MISSING_DATA("Voice Pack Missing"),
  NOT_SUPPORTED("Unsupported on Device"),
  ENGINE_NOT_READY("Initializing"),
}

data class SynthesizedAudioResult(
  val filePath: String,
  val durationMs: Long,
)

class DeviceTtsEngine(context: Context) {
  private val appContext = context.applicationContext
  private val audioOutputDir: File = File(appContext.filesDir, "generated_audio").apply {
    if (!exists()) mkdirs()
  }

  private val _engineState = MutableStateFlow<TtsEngineState>(TtsEngineState.Initializing)
  val engineState: StateFlow<TtsEngineState> = _engineState.asStateFlow()

  private var tts: TextToSpeech? = null

  init {
    tts = TextToSpeech(appContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val instance = tts
        val available = mutableSetOf<String>()
        if (instance != null) {
          VoiceCatalog.languages.forEach { lang ->
            val res = instance.isLanguageAvailable(Locale.forLanguageTag(lang.bcp47Tag))
            if (res >= TextToSpeech.LANG_AVAILABLE) {
              available.add(lang.code)
            }
          }
          val enginePkg = instance.defaultEngine ?: "Android System TTS"
          val count = runCatching { instance.voices?.size ?: 0 }.getOrDefault(0)
          _engineState.value = TtsEngineState.Ready(
            engineName = enginePkg,
            availableLanguageCodes = available,
            voiceCount = count,
          )
        } else {
          _engineState.value = TtsEngineState.Error("System TTS engine returned null instance.")
        }
      } else {
        _engineState.value = TtsEngineState.Error(
          "Android Text-to-Speech engine failed to initialize (code $status). Check device TTS settings.",
        )
      }
    }
  }

  fun checkLanguageAvailability(bcp47Tag: String): LanguageSupportStatus {
    val instance = tts ?: return LanguageSupportStatus.ENGINE_NOT_READY
    if (_engineState.value !is TtsEngineState.Ready) return LanguageSupportStatus.ENGINE_NOT_READY
    return when (instance.isLanguageAvailable(Locale.forLanguageTag(bcp47Tag))) {
      TextToSpeech.LANG_AVAILABLE,
      TextToSpeech.LANG_COUNTRY_AVAILABLE,
      TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE,
      -> LanguageSupportStatus.AVAILABLE
      TextToSpeech.LANG_MISSING_DATA -> LanguageSupportStatus.MISSING_DATA
      else -> LanguageSupportStatus.NOT_SUPPORTED
    }
  }

  private fun configureVoiceAndParams(
    instance: TextToSpeech,
    language: LanguageOption,
    voicePreset: VoicePreset,
    userSpeed: Float,
    userPitch: Float,
  ): Result<Unit> {
    val locale = Locale.forLanguageTag(language.bcp47Tag)
    val langResult = instance.setLanguage(locale)
    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
      return Result.failure(
        IllegalStateException(
          "Language '${language.name}' (${language.bcp47Tag}) is not installed on this device's TTS engine. Install the voice pack in Android Settings > Text-to-Speech, or select English.",
        ),
      )
    }

    val matchingVoice = findBestSystemVoice(instance, locale, voicePreset.gender)
    if (matchingVoice != null) {
      instance.voice = matchingVoice
    }

    val effectiveRate = (userSpeed * voicePreset.rateBias * voicePreset.style.defaultSpeedMultiplier)
      .coerceIn(0.4f, 2.5f)
    val effectivePitch = (userPitch * voicePreset.pitchBias * voicePreset.style.defaultPitchMultiplier)
      .coerceIn(0.5f, 2.0f)

    instance.setSpeechRate(effectiveRate)
    instance.setPitch(effectivePitch)
    return Result.success(Unit)
  }

  private fun findBestSystemVoice(
    instance: TextToSpeech,
    locale: Locale,
    gender: VoiceGender,
  ): Voice? {
    val voices = runCatching { instance.voices }.getOrNull().orEmpty()
    val localVoices = voices.filter { voice ->
      !voice.isNetworkConnectionRequired &&
        voice.locale.language.equals(locale.language, ignoreCase = true)
    }
    if (localVoices.isEmpty()) return null

    val genderHints = if (gender == VoiceGender.FEMALE) {
      listOf("female", "-f-", "#female", "sfg", "tpf", "wavenet-f", "neural-f")
    } else {
      listOf("male", "-m-", "#male", "iom", "tpm", "wavenet-m", "neural-m")
    }
    return localVoices.firstOrNull { voice ->
      val lower = voice.name.lowercase()
      genderHints.any { hint -> lower.contains(hint) }
    } ?: localVoices.firstOrNull()
  }

  fun previewVoice(
    voicePreset: VoicePreset,
    language: LanguageOption,
    speed: Float,
    pitch: Float,
    volume: Float,
  ): Result<Unit> {
    val instance = tts ?: return Result.failure(IllegalStateException("TTS engine is not initialized."))
    if (_engineState.value !is TtsEngineState.Ready) {
      return Result.failure(IllegalStateException("TTS engine is still initializing."))
    }
    val configResult = configureVoiceAndParams(instance, language, voicePreset, speed, pitch)
    if (configResult.isFailure) return configResult

    val params = Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
    }
    val previewSample = if (language.code == "en") {
      "Hi, I am ${voicePreset.name}. ${voicePreset.tagline}."
    } else {
      language.sampleText
    }
    val speakRes = instance.speak(
      previewSample,
      TextToSpeech.QUEUE_FLUSH,
      params,
      "preview_${UUID.randomUUID()}",
    )
    return if (speakRes == TextToSpeech.SUCCESS) {
      Result.success(Unit)
    } else {
      Result.failure(IllegalStateException("Device TTS failed to start preview playback (code $speakRes)."))
    }
  }

  fun stopPreview() {
    runCatching { tts?.stop() }
  }

  suspend fun synthesizeToWavFile(
    text: String,
    voicePreset: VoicePreset,
    language: LanguageOption,
    speed: Float,
    pitch: Float,
    volume: Float,
  ): Result<SynthesizedAudioResult> = withContext(Dispatchers.IO) {
    val instance = tts ?: return@withContext Result.failure(
      IllegalStateException("Android Text-to-Speech engine is unavailable."),
    )
    if (_engineState.value !is TtsEngineState.Ready) {
      return@withContext Result.failure(
        IllegalStateException("Android Text-to-Speech engine is not ready yet."),
      )
    }

    val configResult = configureVoiceAndParams(instance, language, voicePreset, speed, pitch)
    if (configResult.isFailure) {
      return@withContext Result.failure(configResult.exceptionOrNull()!!)
    }

    val utteranceId = "ayan_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
    val outputFile = File(audioOutputDir, "$utteranceId.wav")
    val params = Bundle().apply {
      putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f))
    }

    val synthesisResult = suspendCancellableCoroutine<Result<File>> { cont ->
      instance.setOnUtteranceProgressListener(
        object : UtteranceProgressListener() {
          override fun onStart(id: String?) {}

          override fun onDone(id: String?) {
            if (id == utteranceId && cont.isActive) {
              cont.resume(Result.success(outputFile))
            }
          }

          @Deprecated("Deprecated in Java")
          override fun onError(id: String?) {
            if (id == utteranceId && cont.isActive) {
              cont.resume(Result.failure(IllegalStateException("TTS synthesis failed.")))
            }
          }

          override fun onError(id: String?, errorCode: Int) {
            if (id == utteranceId && cont.isActive) {
              cont.resume(
                Result.failure(
                  IllegalStateException("TTS synthesis failed with engine error code $errorCode."),
                ),
              )
            }
          }
        },
      )

      val enqueueStatus = instance.synthesizeToFile(text, params, outputFile, utteranceId)
      if (enqueueStatus != TextToSpeech.SUCCESS && cont.isActive) {
        cont.resume(
          Result.failure(
            IllegalStateException("Unable to enqueue synthesis request (status $enqueueStatus)."),
          ),
        )
      }

      cont.invokeOnCancellation {
        runCatching { instance.stop() }
        if (outputFile.exists()) outputFile.delete()
      }
    }

    synthesisResult.fold(
      onSuccess = { file ->
        if (!file.exists() || file.length() <= 44L) {
          Result.failure(
            IllegalStateException(
              "TTS engine did not produce valid audio bytes for '${language.name}'. Ensure the voice pack is installed.",
            ),
          )
        } else {
          val durationMs = readAudioDurationMs(file)
          Result.success(SynthesizedAudioResult(filePath = file.absolutePath, durationMs = durationMs))
        }
      },
      onFailure = { error -> Result.failure(error) },
    )
  }

  private fun readAudioDurationMs(file: File): Long {
    val retriever = MediaMetadataRetriever()
    return try {
      retriever.setDataSource(file.absolutePath)
      retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    } catch (_: Exception) {
      0L
    } finally {
      runCatching { retriever.release() }
    }
  }

  fun shutdown() {
    runCatching {
      tts?.stop()
      tts?.shutdown()
      tts = null
    }
  }
}
