package com.example

import com.example.audio.UnconfiguredFirebaseAiVoiceRepository
import com.example.data.local.PasswordHasher
import com.example.model.BillingCycle
import com.example.model.SubscriptionPlan
import com.example.model.VoiceCatalog
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun passwordHasher_verifiesCorrectAndRejectsWrongPassword() {
    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hash("ayan-secret-123", salt)
    assertTrue(PasswordHasher.verify("ayan-secret-123", salt, hash))
    assertFalse(PasswordHasher.verify("wrong-password", salt, hash))
    assertNotEquals("ayan-secret-123", hash)
  }

  @Test
  fun subscriptionPlans_applyYearlyDiscountAndCreditLimits() {
    assertEquals(0, SubscriptionPlan.FREE.effectiveMonthlyPrice(BillingCycle.YEARLY))
    assertEquals(12, SubscriptionPlan.BASIC.effectiveMonthlyPrice(BillingCycle.MONTHLY))
    assertEquals(9, SubscriptionPlan.BASIC.effectiveMonthlyPrice(BillingCycle.YEARLY))
    assertEquals(29, SubscriptionPlan.PRO.effectiveMonthlyPrice(BillingCycle.MONTHLY))
    assertEquals(23, SubscriptionPlan.PRO.effectiveMonthlyPrice(BillingCycle.YEARLY))
    assertEquals(250_000, SubscriptionPlan.PRO.monthlyCredits)
  }

  @Test
  fun unconfiguredCloudRepository_refusesFakeAudioAndReportsNotice() = runTest {
    val repo = UnconfiguredFirebaseAiVoiceRepository()
    assertFalse(repo.status.value.isConfigured)
    val result = repo.synthesizeCloudSpeech(
      text = "Hello",
      language = VoiceCatalog.languages.first(),
      voice = VoiceCatalog.voices.first(),
      speed = 1.0f,
      pitch = 1.0f,
    )
    assertTrue(result.isFailure)
  }
}
