package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        SurahProgressEntity::class,
        GameStageProgressEntity::class,
        QuizAttemptEntity::class,
        PurchasedUpgradeEntity::class,
        AppSettingsEntity::class,
        CustomAudioTimingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SafinehDatabase : RoomDatabase() {
    abstract fun childProfileDao(): ChildProfileDao
    abstract fun surahProgressDao(): SurahProgressDao
    abstract fun gameStageProgressDao(): GameStageProgressDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun purchasedUpgradeDao(): PurchasedUpgradeDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun customAudioTimingDao(): CustomAudioTimingDao

    companion object {
        @Volatile
        private var INSTANCE: SafinehDatabase? = null

        fun getInstance(context: Context): SafinehDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafinehDatabase::class.java,
                    "safineh_qorani_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
