package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [UserEntity::class, GenerationEntity::class, ApiUsageLogEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AyanDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun generationDao(): GenerationDao
  abstract fun apiUsageLogDao(): ApiUsageLogDao

  companion object {
    @Volatile
    private var INSTANCE: AyanDatabase? = null

    fun getInstance(context: Context): AyanDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AyanDatabase::class.java,
          "ayan_ai_studio.db",
        ).build().also { INSTANCE = it }
      }
  }
}
