package com.example.model

enum class UserRole(val label: String) {
  USER("Creator"),
  ADMIN("Workspace Admin"),
}

enum class BillingCycle(val label: String, val discountLabel: String?) {
  MONTHLY("Monthly", null),
  YEARLY("Yearly", "Save 20%"),
}

enum class SubscriptionPlan(
  val id: String,
  val displayName: String,
  val tagline: String,
  val monthlyPriceUsd: Int,
  val yearlyMonthlyPriceUsd: Int,
  val monthlyCredits: Int,
  val maxCharsPerRequest: Int,
  val features: List<String>,
) {
  FREE(
    id = "FREE",
    displayName = "Free Plan",
    tagline = "Explore natural voice synthesis",
    monthlyPriceUsd = 0,
    yearlyMonthlyPriceUsd = 0,
    monthlyCredits = 5_000,
    maxCharsPerRequest = 800,
    features = listOf(
      "5,000 monthly credits",
      "Up to 800 chars per generation",
      "Standard voice styles",
      "Real WAV audio playback & export",
    ),
  ),
  BASIC(
    id = "BASIC",
    displayName = "Basic Plan",
    tagline = "For creators, educators & podcasts",
    monthlyPriceUsd = 12,
    yearlyMonthlyPriceUsd = 9,
    monthlyCredits = 50_000,
    maxCharsPerRequest = 3_000,
    features = listOf(
      "50,000 monthly credits",
      "Up to 3,000 chars per generation",
      "All 10+ supported languages",
      "Priority export & saved library",
    ),
  ),
  PRO(
    id = "PRO",
    displayName = "Pro Plan",
    tagline = "Studio-grade production capacity",
    monthlyPriceUsd = 29,
    yearlyMonthlyPriceUsd = 23,
    monthlyCredits = 250_000,
    maxCharsPerRequest = 10_000,
    features = listOf(
      "250,000 monthly credits",
      "Up to 10,000 chars per generation",
      "All styles: Narration, Story & Pro",
      "Full studio history & admin analytics",
    ),
  );

  fun effectiveMonthlyPrice(cycle: BillingCycle): Int =
    if (cycle == BillingCycle.YEARLY) yearlyMonthlyPriceUsd else monthlyPriceUsd

  companion object {
    fun fromId(raw: String): SubscriptionPlan =
      entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: FREE
  }
}

enum class VoiceGender(val label: String) {
  FEMALE("Female"),
  MALE("Male"),
}

enum class VoiceStyle(
  val label: String,
  val description: String,
  val defaultSpeedMultiplier: Float,
  val defaultPitchMultiplier: Float,
) {
  PROFESSIONAL("Professional", "Crisp, balanced studio delivery", 1.0f, 1.0f),
  FRIENDLY("Friendly", "Warm, upbeat conversational tone", 1.05f, 1.08f),
  STORYTELLING("Storytelling", "Expressive pacing with rich cadence", 0.92f, 0.96f),
  NARRATION("Narration", "Calm, authoritative documentary voice", 0.95f, 0.90f);

  companion object {
    fun fromName(raw: String): VoiceStyle =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PROFESSIONAL
  }
}

enum class TtsEngineMode(val label: String) {
  CLOUD_AI("Cloud AI Speech (Firebase)"),
  DEVICE_TTS("Device TTS Engine (Local WAV)");

  companion object {
    fun fromName(raw: String): TtsEngineMode =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DEVICE_TTS
  }
}

data class LanguageOption(
  val code: String,
  val bcp47Tag: String,
  val name: String,
  val nativeName: String,
  val sampleText: String,
)

data class VoicePreset(
  val id: String,
  val name: String,
  val gender: VoiceGender,
  val style: VoiceStyle,
  val pitchBias: Float,
  val rateBias: Float,
  val tagline: String,
)

data class SampleScript(
  val title: String,
  val languageCode: String,
  val style: VoiceStyle,
  val text: String,
)

object VoiceCatalog {
  val languages: List<LanguageOption> = listOf(
    LanguageOption(
      code = "en",
      bcp47Tag = "en-US",
      name = "English",
      nativeName = "English (US)",
      sampleText = "Welcome to Ayan AI. Your scripts transform into clear, natural speech in seconds.",
    ),
    LanguageOption(
      code = "ur",
      bcp47Tag = "ur-PK",
      name = "Urdu",
      nativeName = "اردو",
      sampleText = "ایان اے آئی میں خوش آمدید۔ آپ کا متن قدرتی آواز میں تبدیل ہونے کے لیے تیار ہے۔",
    ),
    LanguageOption(
      code = "ar",
      bcp47Tag = "ar-SA",
      name = "Arabic",
      nativeName = "العربية",
      sampleText = "مرحبا بكم في أيان للذكاء الاصطناعي. نصك جاهز للتحويل إلى صوت واضح وطبيعي.",
    ),
    LanguageOption(
      code = "hi",
      bcp47Tag = "hi-IN",
      name = "Hindi",
      nativeName = "हिन्दी",
      sampleText = "अयान एआई में आपका स्वागत है। आपका लेखन स्वाभाविक आवाज़ में बदलने के लिए तैयार है।",
    ),
    LanguageOption(
      code = "es",
      bcp47Tag = "es-ES",
      name = "Spanish",
      nativeName = "Español",
      sampleText = "Bienvenido a Ayan AI. Convierte tus textos en voz clara y natural al instante.",
    ),
    LanguageOption(
      code = "fr",
      bcp47Tag = "fr-FR",
      name = "French",
      nativeName = "Français",
      sampleText = "Bienvenue sur Ayan AI. Transformez vos textes en voix claire et naturelle.",
    ),
    LanguageOption(
      code = "de",
      bcp47Tag = "de-DE",
      name = "German",
      nativeName = "Deutsch",
      sampleText = "Willkommen bei Ayan AI. Ihre Texte werden klar und natürlich vorgelesen.",
    ),
    LanguageOption(
      code = "tr",
      bcp47Tag = "tr-TR",
      name = "Turkish",
      nativeName = "Türkçe",
      sampleText = "Ayan AI stüdyosuna hoş geldiniz. Metniniz doğal sese dönüştürülmeye hazır.",
    ),
    LanguageOption(
      code = "pt",
      bcp47Tag = "pt-BR",
      name = "Portuguese",
      nativeName = "Português",
      sampleText = "Bem-vindo ao Ayan AI. Seu texto está pronto para virar áudio natural.",
    ),
    LanguageOption(
      code = "ja",
      bcp47Tag = "ja-JP",
      name = "Japanese",
      nativeName = "日本語",
      sampleText = "アヤンAIへようこそ。テキストを自然な音声に変換する準備が整いました。",
    ),
  )

  val voices: List<VoicePreset> = listOf(
    VoicePreset(
      id = "aria_pro",
      name = "Aria",
      gender = VoiceGender.FEMALE,
      style = VoiceStyle.PROFESSIONAL,
      pitchBias = 1.06f,
      rateBias = 1.0f,
      tagline = "Clear executive studio presenter",
    ),
    VoicePreset(
      id = "zayn_pro",
      name = "Zayn",
      gender = VoiceGender.MALE,
      style = VoiceStyle.PROFESSIONAL,
      pitchBias = 0.88f,
      rateBias = 0.98f,
      tagline = "Crisp corporate & product voice",
    ),
    VoicePreset(
      id = "noor_friendly",
      name = "Noor",
      gender = VoiceGender.FEMALE,
      style = VoiceStyle.FRIENDLY,
      pitchBias = 1.12f,
      rateBias = 1.04f,
      tagline = "Warm, engaging conversational host",
    ),
    VoicePreset(
      id = "omar_story",
      name = "Omar",
      gender = VoiceGender.MALE,
      style = VoiceStyle.STORYTELLING,
      pitchBias = 0.82f,
      rateBias = 0.92f,
      tagline = "Deep cinematic audiobook cadence",
    ),
    VoicePreset(
      id = "elena_narration",
      name = "Elena",
      gender = VoiceGender.FEMALE,
      style = VoiceStyle.NARRATION,
      pitchBias = 0.98f,
      rateBias = 0.94f,
      tagline = "Calm documentary & learning narrator",
    ),
    VoicePreset(
      id = "liam_friendly",
      name = "Liam",
      gender = VoiceGender.MALE,
      style = VoiceStyle.FRIENDLY,
      pitchBias = 0.94f,
      rateBias = 1.05f,
      tagline = "Upbeat explainer & podcast co-host",
    ),
  )

  // Clearly labeled static sample scripts (no AI claim) for quick testing
  val sampleScripts: List<SampleScript> = listOf(
    SampleScript(
      title = "SaaS Product Launch",
      languageCode = "en",
      style = VoiceStyle.PROFESSIONAL,
      text = "Introducing Ayan AI Voice Studio. Turn articles, product walkthroughs, and training modules into crystal-clear spoken audio with fine-grained speed, pitch, and style controls.",
    ),
    SampleScript(
      title = "Documentary Narration",
      languageCode = "en",
      style = VoiceStyle.NARRATION,
      text = "Long before satellites mapped the night sky, navigators measured the horizon by starlight, ocean currents, and patience. Every journey began with a single quiet observation.",
    ),
    SampleScript(
      title = "Urdu Greeting",
      languageCode = "ur",
      style = VoiceStyle.FRIENDLY,
      text = "السلام علیکم! ایان اے آئی اسٹوڈیو میں خوش آمدید۔ آج ہم آپ کے الفاظ کو ایک خوبصورت اور واضح آواز میں تبدیل کریں گے۔",
    ),
    SampleScript(
      title = "Arabic Story",
      languageCode = "ar",
      style = VoiceStyle.STORYTELLING,
      text = "في مدينة هادئة على ضفاف البحر، بدأت رحلة الإبداع الصوتي حيث تتحول الكلمات المكتوبة إلى قصص مسموعة تنبض بالحياة.",
    ),
  )
}
