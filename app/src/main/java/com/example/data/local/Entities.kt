package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "users",
  indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val fullName: String,
  val email: String,
  val passwordHash: String,
  val passwordSalt: String,
  val role: String = "USER",
  val planId: String = "FREE",
  val billingCycle: String = "MONTHLY",
  val monthlyCreditsLimit: Int = 5_000,
  val creditsUsed: Int = 0,
  val isActive: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "generations",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["userId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["userId"])],
)
data class GenerationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val userId: Long,
  val title: String,
  val inputText: String,
  val characterCount: Int,
  val wordCount: Int,
  val languageCode: String,
  val languageName: String,
  val voiceId: String,
  val voiceName: String,
  val voiceGender: String,
  val voiceStyle: String,
  val speed: Float,
  val pitch: Float,
  val volume: Float,
  val engineType: String,
  val audioFilePath: String,
  val durationMs: Long,
  val creditsConsumed: Int,
  val isSaved: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "api_usage_logs",
  indices = [Index(value = ["userId"]), Index(value = ["timestamp"])],
)
data class ApiUsageLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val userId: Long,
  val userEmail: String,
  val engineType: String,
  val languageCode: String,
  val charactersProcessed: Int,
  val status: String,
  val detailMessage: String,
  val timestamp: Long = System.currentTimeMillis(),
)
