package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildProfileDao {
    @Query("SELECT * FROM child_profiles ORDER BY createdAtMs ASC")
    fun observeAll(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles ORDER BY createdAtMs ASC")
    suspend fun getAllOnce(): List<ChildProfileEntity>

    @Query("SELECT * FROM child_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChildProfileEntity): Long

    @Query("DELETE FROM child_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM child_profiles")
    suspend fun deleteAll()
}

@Dao
interface SurahProgressDao {
    @Query("SELECT * FROM surah_progress WHERE childId = :childId")
    fun observeForChild(childId: Long): Flow<List<SurahProgressEntity>>

    @Query("SELECT * FROM surah_progress")
    suspend fun getAllOnce(): List<SurahProgressEntity>

    @Query("SELECT * FROM surah_progress WHERE childId = :childId AND surahNumber = :surahNumber LIMIT 1")
    suspend fun getOne(childId: Long, surahNumber: Int): SurahProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SurahProgressEntity)

    @Query("DELETE FROM surah_progress")
    suspend fun deleteAll()
}

@Dao
interface GameStageProgressDao {
    @Query("SELECT * FROM game_stage_progress WHERE childId = :childId")
    fun observeForChild(childId: Long): Flow<List<GameStageProgressEntity>>

    @Query("SELECT * FROM game_stage_progress")
    suspend fun getAllOnce(): List<GameStageProgressEntity>

    @Query("SELECT * FROM game_stage_progress WHERE childId = :childId AND surahNumber = :surahNumber AND gameId = :gameId LIMIT 1")
    suspend fun getOne(childId: Long, surahNumber: Int, gameId: String): GameStageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: GameStageProgressEntity)

    @Query("DELETE FROM game_stage_progress")
    suspend fun deleteAll()
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts WHERE childId = :childId ORDER BY timestampMs DESC")
    fun observeForChild(childId: Long): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts")
    suspend fun getAllOnce(): List<QuizAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: QuizAttemptEntity): Long

    @Query("DELETE FROM quiz_attempts")
    suspend fun deleteAll()
}

@Dao
interface PurchasedUpgradeDao {
    @Query("SELECT * FROM purchased_upgrades WHERE childId = :childId")
    fun observeForChild(childId: Long): Flow<List<PurchasedUpgradeEntity>>

    @Query("SELECT * FROM purchased_upgrades")
    suspend fun getAllOnce(): List<PurchasedUpgradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PurchasedUpgradeEntity)

    @Query("DELETE FROM purchased_upgrades")
    suspend fun deleteAll()
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: AppSettingsEntity)
}

@Dao
interface CustomAudioTimingDao {
    @Query("SELECT * FROM custom_audio_timings WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getForSurah(surahNumber: Int): List<CustomAudioTimingEntity>

    @Query("SELECT * FROM custom_audio_timings")
    suspend fun getAllOnce(): List<CustomAudioTimingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CustomAudioTimingEntity>)

    @Query("DELETE FROM custom_audio_timings")
    suspend fun deleteAll()
}
