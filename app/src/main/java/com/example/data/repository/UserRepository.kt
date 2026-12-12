package com.example.data.repository

import com.example.data.local.ApiUsageLogDao
import com.example.data.local.ApiUsageLogEntity
import com.example.data.local.GenerationDao
import com.example.data.local.GenerationEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.SessionPreferences
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.model.BillingCycle
import com.example.model.SubscriptionPlan
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow

class UserRepository(
  private val userDao: UserDao,
  private val generationDao: GenerationDao,
  private val apiUsageLogDao: ApiUsageLogDao,
  private val sessionPreferences: SessionPreferences,
) {
  val loggedInUserIdFlow: Flow<Long?> = sessionPreferences.loggedInUserId
  val darkModeFlow: Flow<Boolean?> = sessionPreferences.darkModeEnabled

  fun observeUser(userId: Long): Flow<UserEntity?> = userDao.observeUser(userId)

  fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()

  fun observeUserGenerations(userId: Long): Flow<List<GenerationEntity>> =
    generationDao.observeUserGenerations(userId)

  fun observeAllGenerations(): Flow<List<GenerationEntity>> =
    generationDao.observeAllGenerations()

  fun observeRecentApiLogs(): Flow<List<ApiUsageLogEntity>> =
    apiUsageLogDao.observeRecentLogs()

  suspend fun setDarkMode(enabled: Boolean) {
    sessionPreferences.setDarkModeEnabled(enabled)
  }

  suspend fun register(
    fullName: String,
    email: String,
    password: String,
    requestedRole: UserRole,
  ): Result<UserEntity> {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim().lowercase()
    if (cleanName.length < 2) {
      return Result.failure(IllegalArgumentException("Enter your full name (at least 2 characters)."))
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return Result.failure(IllegalArgumentException("Enter a valid email address."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    }
    if (userDao.findByEmail(cleanEmail) != null) {
      return Result.failure(IllegalStateException("An account with this email already exists."))
    }

    val isFirstAccount = userDao.countUsers() == 0
    val assignedRole = if (isFirstAccount) UserRole.ADMIN else requestedRole
    val salt = PasswordHasher.generateSalt()
    val hash = PasswordHasher.hash(password, salt)
    val entity = UserEntity(
      fullName = cleanName,
      email = cleanEmail,
      passwordHash = hash,
      passwordSalt = salt,
      role = assignedRole.name,
      planId = SubscriptionPlan.FREE.id,
      billingCycle = BillingCycle.MONTHLY.name,
      monthlyCreditsLimit = SubscriptionPlan.FREE.monthlyCredits,
      creditsUsed = 0,
      isActive = true,
    )
    val id = userDao.insertUser(entity)
    val created = userDao.findById(id) ?: entity.copy(id = id)
    sessionPreferences.setLoggedInUserId(created.id)
    return Result.success(created)
  }

  suspend fun login(email: String, password: String): Result<UserEntity> {
    val cleanEmail = email.trim().lowercase()
    if (cleanEmail.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Email and password are required."))
    }
    val user = userDao.findByEmail(cleanEmail)
      ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
    if (!PasswordHasher.verify(password, user.passwordSalt, user.passwordHash)) {
      return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
    }
    if (!user.isActive) {
      return Result.failure(IllegalStateException("This account is currently suspended by an administrator."))
    }
    sessionPreferences.setLoggedInUserId(user.id)
    return Result.success(user)
  }

  suspend fun signOut() {
    sessionPreferences.setLoggedInUserId(null)
  }

  suspend fun updateSubscription(
    userId: Long,
    plan: SubscriptionPlan,
    cycle: BillingCycle,
  ) {
    userDao.updateSubscription(
      userId = userId,
      planId = plan.id,
      billingCycle = cycle.name,
      monthlyCreditsLimit = plan.monthlyCredits,
    )
  }

  suspend fun recordGeneration(
    userId: Long,
    userEmail: String,
    generation: GenerationEntity,
  ): Long {
    val id = generationDao.insertGeneration(generation)
    userDao.incrementCreditsUsed(userId, generation.creditsConsumed)
    apiUsageLogDao.insertLog(
      ApiUsageLogEntity(
        userId = userId,
        userEmail = userEmail,
        engineType = generation.engineType,
        languageCode = generation.languageCode,
        charactersProcessed = generation.characterCount,
        status = "SUCCESS",
        detailMessage = "Synthesized ${generation.wordCount} words with ${generation.voiceName}",
      ),
    )
    return id
  }

  suspend fun logApiAttempt(
    userId: Long,
    userEmail: String,
    engineType: String,
    languageCode: String,
    charactersProcessed: Int,
    status: String,
    detailMessage: String,
  ) {
    apiUsageLogDao.insertLog(
      ApiUsageLogEntity(
        userId = userId,
        userEmail = userEmail,
        engineType = engineType,
        languageCode = languageCode,
        charactersProcessed = charactersProcessed,
        status = status,
        detailMessage = detailMessage,
      ),
    )
  }

  suspend fun toggleSaved(generationId: Long, isSaved: Boolean) {
    generationDao.setSaved(generationId, isSaved)
  }

  suspend fun deleteGeneration(generationId: Long) {
    generationDao.deleteGeneration(generationId)
  }

  suspend fun adminUpdateUserPlan(
    userId: Long,
    plan: SubscriptionPlan,
    cycle: BillingCycle,
  ) {
    userDao.updateSubscription(
      userId = userId,
      planId = plan.id,
      billingCycle = cycle.name,
      monthlyCreditsLimit = plan.monthlyCredits,
    )
  }

  suspend fun adminAdjustCredits(userId: Long, newLimit: Int, newUsed: Int) {
    userDao.updateUserCredits(
      userId = userId,
      newLimit = newLimit.coerceAtLeast(0),
      newUsed = newUsed.coerceAtLeast(0),
    )
  }

  suspend fun adminToggleActive(userId: Long, active: Boolean) {
    userDao.setUserActive(userId, active)
  }

  suspend fun adminSetRole(userId: Long, role: UserRole) {
    userDao.setUserRole(userId, role.name)
  }
}
