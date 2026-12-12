package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  suspend fun findById(userId: Long): UserEntity?

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  fun observeUser(userId: Long): Flow<UserEntity?>

  @Query("SELECT * FROM users ORDER BY createdAt DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun countUsers(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity): Long

  @Query(
    """
    UPDATE users
    SET planId = :planId,
        billingCycle = :billingCycle,
        monthlyCreditsLimit = :monthlyCreditsLimit
    WHERE id = :userId
    """,
  )
  suspend fun updateSubscription(
    userId: Long,
    planId: String,
    billingCycle: String,
    monthlyCreditsLimit: Int,
  )

  @Query("UPDATE users SET creditsUsed = creditsUsed + :delta WHERE id = :userId")
  suspend fun incrementCreditsUsed(userId: Long, delta: Int)

  @Query("UPDATE users SET monthlyCreditsLimit = :newLimit, creditsUsed = :newUsed WHERE id = :userId")
  suspend fun updateUserCredits(userId: Long, newLimit: Int, newUsed: Int)

  @Query("UPDATE users SET isActive = :active WHERE id = :userId")
  suspend fun setUserActive(userId: Long, active: Boolean)

  @Query("UPDATE users SET role = :role WHERE id = :userId")
  suspend fun setUserRole(userId: Long, role: String)
}

@Dao
interface GenerationDao {
  @Query("SELECT * FROM generations WHERE userId = :userId ORDER BY createdAt DESC")
  fun observeUserGenerations(userId: Long): Flow<List<GenerationEntity>>

  @Query("SELECT * FROM generations ORDER BY createdAt DESC")
  fun observeAllGenerations(): Flow<List<GenerationEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGeneration(generation: GenerationEntity): Long

  @Query("UPDATE generations SET isSaved = :saved WHERE id = :generationId")
  suspend fun setSaved(generationId: Long, saved: Boolean)

  @Query("DELETE FROM generations WHERE id = :generationId")
  suspend fun deleteGeneration(generationId: Long)
}

@Dao
interface ApiUsageLogDao {
  @Query("SELECT * FROM api_usage_logs ORDER BY timestamp DESC LIMIT 100")
  fun observeRecentLogs(): Flow<List<ApiUsageLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: ApiUsageLogEntity): Long
}
