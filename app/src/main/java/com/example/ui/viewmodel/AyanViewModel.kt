package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.AiVoiceRepository
import com.example.audio.AudioExporter
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioPlayerManager
import com.example.audio.CloudAiStatus
import com.example.audio.DeviceTtsEngine
import com.example.audio.LanguageSupportStatus
import com.example.audio.TtsEngineState
import com.example.audio.UnconfiguredFirebaseAiVoiceRepository
import com.example.data.local.ApiUsageLogEntity
import com.example.data.local.AyanDatabase
import com.example.data.local.GenerationEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.repository.UserRepository
import com.example.model.BillingCycle
import com.example.model.LanguageOption
import com.example.model.SampleScript
import com.example.model.SubscriptionPlan
import com.example.model.TtsEngineMode
import com.example.model.UserRole
import com.example.model.VoiceCatalog
import com.example.model.VoicePreset
import com.example.model.VoiceStyle
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthState {
  data object Loading : AuthState
  data object SignedOut : AuthState
  data class SignedIn(val user: UserEntity) : AuthState
}

data class StudioUiState(
  val title: String = "",
  val scriptText: String = "",
  val selectedLanguage: LanguageOption = VoiceCatalog.languages.first(),
  val selectedVoice: VoicePreset = VoiceCatalog.voices.first(),
  val selectedStyle: VoiceStyle = VoiceCatalog.voices.first().style,
  val speed: Float = 1.0f,
  val pitch: Float = 1.0f,
  val volume: Float = 1.0f,
  val engineMode: TtsEngineMode = TtsEngineMode.DEVICE_TTS,
  val isGenerating: Boolean = false,
  val previewMessage: String? = null,
  val errorMessage: String? = null,
  val successMessage: String? = null,
) {
  val characterCount: Int get() = scriptText.length
  val wordCount: Int
    get() = scriptText.trim().takeIf { it.isNotEmpty() }?.split(Regex("\\s+"))?.size ?: 0
}

@OptIn(ExperimentalCoroutinesApi::class)
class AyanViewModel(
  private val appContext: Context,
  private val userRepository: UserRepository,
  private val sessionPreferences: SessionPreferences,
  private val aiVoiceRepository: AiVoiceRepository,
  private val deviceTtsEngine: DeviceTtsEngine,
) : ViewModel() {

  private val playerManager = AudioPlayerManager(viewModelScope)

  val authState: StateFlow<AuthState> = userRepository.loggedInUserIdFlow
    .flatMapLatest { userId ->
      if (userId == null) {
        flowOf(AuthState.SignedOut)
      } else {
        userRepository.observeUser(userId).map { user ->
          if (user != null && user.isActive) AuthState.SignedIn(user) else AuthState.SignedOut
        }
      }
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = AuthState.Loading,
    )

  val darkModePreference: StateFlow<Boolean?> = userRepository.darkModeFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

  val cloudAiStatus: StateFlow<CloudAiStatus> = aiVoiceRepository.status
  val ttsEngineState: StateFlow<TtsEngineState> = deviceTtsEngine.engineState
  val playbackState: StateFlow<AudioPlaybackState> = playerManager.state

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  private val _isAuthBusy = MutableStateFlow(false)
  val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

  private val _studioState = MutableStateFlow(StudioUiState())
  val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  val userGenerations: StateFlow<List<GenerationEntity>> = authState
    .flatMapLatest { state ->
      if (state is AuthState.SignedIn) {
        userRepository.observeUserGenerations(state.user.id)
      } else {
        flowOf(emptyList())
      }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

  val allUsers: StateFlow<List<UserEntity>> = authState
    .flatMapLatest { state ->
      if (state is AuthState.SignedIn && state.user.role == UserRole.ADMIN.name) {
        userRepository.observeAllUsers()
      } else {
        flowOf(emptyList())
      }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

  val allGenerations: StateFlow<List<GenerationEntity>> = authState
    .flatMapLatest { state ->
      if (state is AuthState.SignedIn && state.user.role == UserRole.ADMIN.name) {
        userRepository.observeAllGenerations()
      } else {
        flowOf(emptyList())
      }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

  val recentApiLogs: StateFlow<List<ApiUsageLogEntity>> = authState
    .flatMapLatest { state ->
      if (state is AuthState.SignedIn && state.user.role == UserRole.ADMIN.name) {
        userRepository.observeRecentApiLogs()
      } else {
        flowOf(emptyList())
      }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

  init {
    viewModelScope.launch {
      sessionPreferences.preferredEngineMode.collect { mode ->
        _studioState.update { it.copy(engineMode = mode) }
      }
    }
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  fun clearAuthError() {
    _authError.value = null
  }

  fun login(email: String, password: String) {
    viewModelScope.launch {
      _isAuthBusy.value = true
      _authError.value = null
      val result = userRepository.login(email, password)
      result.onFailure { err ->
        _authError.value = err.localizedMessage ?: "Sign in failed."
      }
      _isAuthBusy.value = false
    }
  }

  fun register(
    fullName: String,
    email: String,
    password: String,
    role: UserRole,
  ) {
    viewModelScope.launch {
      _isAuthBusy.value = true
      _authError.value = null
      val result = userRepository.register(fullName, email, password, role)
      result.onFailure { err ->
        _authError.value = err.localizedMessage ?: "Registration failed."
      }
      _isAuthBusy.value = false
    }
  }

  fun signOut() {
    viewModelScope.launch {
      playerManager.stopAndClear()
      deviceTtsEngine.stopPreview()
      userRepository.signOut()
    }
  }

  fun setDarkMode(enabled: Boolean) {
    viewModelScope.launch {
      userRepository.setDarkMode(enabled)
    }
  }

  fun setEngineMode(mode: TtsEngineMode) {
    _studioState.update { it.copy(engineMode = mode, errorMessage = null, successMessage = null) }
    viewModelScope.launch {
      sessionPreferences.setPreferredEngineMode(mode)
    }
  }

  fun updateTitle(title: String) {
    _studioState.update { it.copy(title = title.take(80)) }
  }

  fun updateScriptText(text: String) {
    _studioState.update { it.copy(scriptText = text, errorMessage = null, successMessage = null) }
  }

  fun applySampleScript(sample: SampleScript) {
    val lang = VoiceCatalog.languages.firstOrNull { it.code == sample.languageCode }
      ?: VoiceCatalog.languages.first()
    _studioState.update {
      it.copy(
        title = sample.title,
        scriptText = sample.text,
        selectedLanguage = lang,
        selectedStyle = sample.style,
        errorMessage = null,
        successMessage = null,
      )
    }
  }

  fun selectLanguage(language: LanguageOption) {
    _studioState.update { it.copy(selectedLanguage = language, errorMessage = null) }
  }

  fun selectVoice(voice: VoicePreset) {
    _studioState.update {
      it.copy(
        selectedVoice = voice,
        selectedStyle = voice.style,
        errorMessage = null,
      )
    }
  }

  fun selectStyle(style: VoiceStyle) {
    _studioState.update { it.copy(selectedStyle = style) }
  }

  fun setSpeed(speed: Float) {
    _studioState.update { it.copy(speed = speed.coerceIn(0.5f, 2.0f)) }
  }

  fun setPitch(pitch: Float) {
    _studioState.update { it.copy(pitch = pitch.coerceIn(0.6f, 1.6f)) }
  }

  fun setVolume(volume: Float) {
    _studioState.update { it.copy(volume = volume.coerceIn(0.1f, 1.0f)) }
  }

  fun checkLanguageStatus(bcp47Tag: String): LanguageSupportStatus =
    deviceTtsEngine.checkLanguageAvailability(bcp47Tag)

  fun getSampleScripts(): List<SampleScript> = aiVoiceRepository.getSampleScripts()

  fun previewVoice(voice: VoicePreset) {
    val current = _studioState.value
    if (current.engineMode == TtsEngineMode.CLOUD_AI) {
      _studioState.update {
        it.copy(
          errorMessage = cloudAiStatus.value.message,
          previewMessage = null,
        )
      }
      return
    }
    val result = deviceTtsEngine.previewVoice(
      voicePreset = voice,
      language = current.selectedLanguage,
      speed = current.speed,
      pitch = current.pitch,
      volume = current.volume,
    )
    result.fold(
      onSuccess = {
        _studioState.update {
          it.copy(
            previewMessage = "Playing preview for ${voice.name} (${current.selectedLanguage.name})",
            errorMessage = null,
          )
        }
      },
      onFailure = { err ->
        _studioState.update {
          it.copy(
            errorMessage = err.localizedMessage ?: "Voice preview failed.",
            previewMessage = null,
          )
        }
      },
    )
  }

  fun generateSpeech() {
    val signedIn = authState.value as? AuthState.SignedIn ?: return
    val user = signedIn.user
    val studio = _studioState.value
    val text = studio.scriptText.trim()

    if (text.isEmpty()) {
      _studioState.update { it.copy(errorMessage = "Enter text to convert into speech.") }
      return
    }

    val plan = SubscriptionPlan.fromId(user.planId)
    if (text.length > plan.maxCharsPerRequest) {
      _studioState.update {
        it.copy(
          errorMessage = "Your ${plan.displayName} allows up to ${plan.maxCharsPerRequest} characters per request (current: ${text.length}). Upgrade your plan in Account.",
        )
      }
      return
    }

    val remainingCredits = (user.monthlyCreditsLimit - user.creditsUsed).coerceAtLeast(0)
    if (text.length > remainingCredits) {
      _studioState.update {
        it.copy(
          errorMessage = "Insufficient monthly credits ($remainingCredits left, ${text.length} required). Upgrade your plan or ask an Admin to add credits.",
        )
      }
      return
    }

    viewModelScope.launch {
      _studioState.update {
        it.copy(isGenerating = true, errorMessage = null, successMessage = null, previewMessage = null)
      }

      if (studio.engineMode == TtsEngineMode.CLOUD_AI) {
        val cloudResult = aiVoiceRepository.synthesizeCloudSpeech(
          text = text,
          language = studio.selectedLanguage,
          voice = studio.selectedVoice,
          speed = studio.speed,
          pitch = studio.pitch,
        )
        val errMsg = cloudResult.exceptionOrNull()?.localizedMessage
          ?: cloudAiStatus.value.message
        userRepository.logApiAttempt(
          userId = user.id,
          userEmail = user.email,
          engineType = TtsEngineMode.CLOUD_AI.name,
          languageCode = studio.selectedLanguage.code,
          charactersProcessed = text.length,
          status = "UNCONFIGURED_CLOUD",
          detailMessage = errMsg,
        )
        _studioState.update {
          it.copy(isGenerating = false, errorMessage = errMsg)
        }
        return@launch
      }

      val synthResult = deviceTtsEngine.synthesizeToWavFile(
        text = text,
        voicePreset = studio.selectedVoice.copy(style = studio.selectedStyle),
        language = studio.selectedLanguage,
        speed = studio.speed,
        pitch = studio.pitch,
        volume = studio.volume,
      )

      synthResult.fold(
        onSuccess = { audio ->
          val derivedTitle = studio.title.trim().ifEmpty {
            text.split(Regex("\\s+")).take(6).joinToString(" ").take(42)
          }
          val entity = GenerationEntity(
            userId = user.id,
            title = derivedTitle,
            inputText = text,
            characterCount = text.length,
            wordCount = studio.wordCount,
            languageCode = studio.selectedLanguage.code,
            languageName = studio.selectedLanguage.name,
            voiceId = studio.selectedVoice.id,
            voiceName = studio.selectedVoice.name,
            voiceGender = studio.selectedVoice.gender.label,
            voiceStyle = studio.selectedStyle.label,
            speed = studio.speed,
            pitch = studio.pitch,
            volume = studio.volume,
            engineType = TtsEngineMode.DEVICE_TTS.name,
            audioFilePath = audio.filePath,
            durationMs = audio.durationMs,
            creditsConsumed = text.length,
            isSaved = false,
          )
          val insertedId = userRepository.recordGeneration(user.id, user.email, entity)
          val savedEntity = entity.copy(id = insertedId)
          playerManager.loadAndPlay(savedEntity)
          _studioState.update {
            it.copy(
              isGenerating = false,
              successMessage = "Generated real WAV audio (${text.length} credits used). Playing now.",
            )
          }
        },
        onFailure = { err ->
          val msg = err.localizedMessage ?: "Audio synthesis failed."
          userRepository.logApiAttempt(
            userId = user.id,
            userEmail = user.email,
            engineType = TtsEngineMode.DEVICE_TTS.name,
            languageCode = studio.selectedLanguage.code,
            charactersProcessed = text.length,
            status = "ERROR",
            detailMessage = msg,
          )
          _studioState.update {
            it.copy(isGenerating = false, errorMessage = msg)
          }
        },
      )
    }
  }

  fun playGeneration(generation: GenerationEntity) {
    playerManager.loadAndPlay(generation)
  }

  fun togglePlayPause() {
    playerManager.togglePlayPause()
  }

  fun seekTo(positionMs: Long) {
    playerManager.seekTo(positionMs)
  }

  fun setPlaybackSpeed(speed: Float) {
    playerManager.setPlaybackSpeed(speed)
  }

  fun setPlayerVolume(volume: Float) {
    playerManager.setVolume(volume)
  }

  fun stopPlayer() {
    playerManager.stopAndClear()
  }

  fun toggleSaved(generation: GenerationEntity) {
    viewModelScope.launch {
      userRepository.toggleSaved(generation.id, !generation.isSaved)
    }
  }

  fun deleteGeneration(generation: GenerationEntity) {
    viewModelScope.launch {
      if (playbackState.value.generationId == generation.id) {
        playerManager.stopAndClear()
      }
      runCatching { File(generation.audioFilePath).delete() }
      userRepository.deleteGeneration(generation.id)
      _snackbarMessage.value = "Deleted \"${generation.title}\""
    }
  }

  fun exportGeneration(generation: GenerationEntity) {
    viewModelScope.launch {
      val result = AudioExporter.exportToDownloads(
        context = appContext,
        sourcePath = generation.audioFilePath,
        title = generation.title,
      )
      _snackbarMessage.value = result.fold(
        onSuccess = { pathMsg -> pathMsg },
        onFailure = { err -> err.localizedMessage ?: "Export failed." },
      )
    }
  }

  fun shareGeneration(generation: GenerationEntity) {
    val result = AudioExporter.shareAudio(
      context = appContext,
      sourcePath = generation.audioFilePath,
      title = generation.title,
    )
    result.onFailure { err ->
      _snackbarMessage.value = err.localizedMessage ?: "Unable to share audio file."
    }
  }

  fun updatePlan(plan: SubscriptionPlan, cycle: BillingCycle) {
    val user = (authState.value as? AuthState.SignedIn)?.user ?: return
    viewModelScope.launch {
      userRepository.updateSubscription(user.id, plan, cycle)
      _snackbarMessage.value = "Switched to ${plan.displayName} (${cycle.label})"
    }
  }

  fun adminUpdateUserPlan(targetUser: UserEntity, plan: SubscriptionPlan) {
    viewModelScope.launch {
      val cycle = runCatching { BillingCycle.valueOf(targetUser.billingCycle) }
        .getOrDefault(BillingCycle.MONTHLY)
      userRepository.adminUpdateUserPlan(targetUser.id, plan, cycle)
      _snackbarMessage.value = "Updated ${targetUser.fullName} to ${plan.displayName}"
    }
  }

  fun adminAddCredits(targetUser: UserEntity, bonusCredits: Int) {
    viewModelScope.launch {
      userRepository.adminAdjustCredits(
        userId = targetUser.id,
        newLimit = targetUser.monthlyCreditsLimit + bonusCredits,
        newUsed = targetUser.creditsUsed,
      )
      _snackbarMessage.value = "Added $bonusCredits credits to ${targetUser.fullName}"
    }
  }

  fun adminResetMonthlyUsage(targetUser: UserEntity) {
    viewModelScope.launch {
      userRepository.adminAdjustCredits(
        userId = targetUser.id,
        newLimit = targetUser.monthlyCreditsLimit,
        newUsed = 0,
      )
      _snackbarMessage.value = "Reset monthly usage for ${targetUser.fullName}"
    }
  }

  fun adminToggleUserActive(targetUser: UserEntity) {
    val currentId = (authState.value as? AuthState.SignedIn)?.user?.id
    if (targetUser.id == currentId) {
      _snackbarMessage.value = "You cannot suspend your own active admin session."
      return
    }
    viewModelScope.launch {
      userRepository.adminToggleActive(targetUser.id, !targetUser.isActive)
    }
  }

  fun adminToggleRole(targetUser: UserEntity) {
    val currentId = (authState.value as? AuthState.SignedIn)?.user?.id
    if (targetUser.id == currentId) {
      _snackbarMessage.value = "You cannot demote your own active admin session."
      return
    }
    val nextRole = if (targetUser.role == UserRole.ADMIN.name) UserRole.USER else UserRole.ADMIN
    viewModelScope.launch {
      userRepository.adminSetRole(targetUser.id, nextRole)
      _snackbarMessage.value = "${targetUser.fullName} is now ${nextRole.label}"
    }
  }

  override fun onCleared() {
    super.onCleared()
    playerManager.release()
    deviceTtsEngine.shutdown()
  }

  companion object {
    fun provideFactory(context: Context): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val appCtx = context.applicationContext
        val db = AyanDatabase.getInstance(appCtx)
        val prefs = SessionPreferences(appCtx)
        val repo = UserRepository(
          userDao = db.userDao(),
          generationDao = db.generationDao(),
          apiUsageLogDao = db.apiUsageLogDao(),
          sessionPreferences = prefs,
        )
        AyanViewModel(
          appContext = appCtx,
          userRepository = repo,
          sessionPreferences = prefs,
          aiVoiceRepository = UnconfiguredFirebaseAiVoiceRepository(),
          deviceTtsEngine = DeviceTtsEngine(appCtx),
        )
      }
    }
  }
}
