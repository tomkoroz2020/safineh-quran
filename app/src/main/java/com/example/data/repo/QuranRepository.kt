package com.example.data.repo

import android.content.Context
import android.net.Uri
import com.example.core.model.AudioAssetStatus
import com.example.core.model.AudioManifestDataset
import com.example.core.model.AudioManifestEntry
import com.example.core.model.AyahTiming
import com.example.core.model.QuranDataset
import com.example.core.model.Surah
import com.example.core.model.TimingVerificationStatus
import com.example.data.local.CustomAudioTimingDao
import com.example.data.local.CustomAudioTimingEntity
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class ResolvedSurahAudio(
    val surahNumber: Int,
    val reciter: String,
    val status: AudioAssetStatus,
    val timingStatus: TimingVerificationStatus,
    val localFile: File?,
    val rawResId: Int,
    val assetPath: String?,
    val timings: List<AyahTiming>
)

class QuranRepository(
    private val context: Context,
    private val timingDao: CustomAudioTimingDao,
    private val moshi: Moshi = Moshi.Builder().build()
) {
    private val cachedSurahs: List<Surah> by lazy { loadSurahsFromAssets() }
    private val cachedAudioManifest: Map<Int, AudioManifestEntry> by lazy { loadAudioManifest() }

    private fun loadSurahsFromAssets(): List<Surah> {
        val json = context.assets.open("quran_data.json").bufferedReader().use { it.readText() }
        val adapter = moshi.adapter(QuranDataset::class.java)
        return adapter.fromJson(json)?.surahs.orEmpty()
    }

    private fun loadAudioManifest(): Map<Int, AudioManifestEntry> {
        val json = context.assets.open("audio_manifest.json").bufferedReader().use { it.readText() }
        val adapter = moshi.adapter(AudioManifestDataset::class.java)
        return adapter.fromJson(json)?.entries?.associateBy { it.surahNumber }.orEmpty()
    }

    fun getAllSurahs(): List<Surah> = cachedSurahs

    fun getSurah(surahNumber: Int): Surah? = cachedSurahs.find { it.number == surahNumber }

    suspend fun resolveAudioForSurah(surahNumber: Int): ResolvedSurahAudio = withContext(Dispatchers.IO) {
        val entry = cachedAudioManifest[surahNumber]
        val reciter = entry?.reciter ?: "حنانه خلفی"
        val fileName = entry?.audioFileName ?: "surah_${surahNumber.toString().padStart(3, '0')}.mp3"
        val resName = entry?.audioResourceName ?: "surah_${surahNumber.toString().padStart(3, '0')}"

        val localDir = File(context.filesDir, "quran_audio")
        val localFile = File(localDir, fileName).takeIf { it.exists() && it.length() > 0L }

        val rawResId = context.resources.getIdentifier(resName, "raw", context.packageName)

        val assetPath = try {
            val assetsList = context.assets.list("audio").orEmpty()
            if (fileName in assetsList) "audio/$fileName" else null
        } catch (_: Exception) {
            null
        }

        val assetStatus = when {
            localFile != null -> AudioAssetStatus.AVAILABLE_LOCAL
            rawResId != 0 || assetPath != null -> AudioAssetStatus.AVAILABLE_BUNDLED
            else -> AudioAssetStatus.MISSING_ASSET
        }

        val dbTimings = timingDao.getForSurah(surahNumber)
        val mergedTimings = if (dbTimings.isNotEmpty()) {
            val map = dbTimings.associateBy { it.ayahNumber }
            (entry?.ayahTimings ?: emptyList()).map { base ->
                val custom = map[base.ayahNumber]
                if (custom != null) {
                    AyahTiming(
                        ayahNumber = base.ayahNumber,
                        startMs = custom.startMs,
                        endMs = custom.endMs,
                        verified = custom.verified
                    )
                } else {
                    base
                }
            }
        } else {
            entry?.ayahTimings ?: emptyList()
        }

        val allVerified = mergedTimings.isNotEmpty() && mergedTimings.all {
            it.verified && it.startMs != null && it.endMs != null && it.endMs > it.startMs
        }

        ResolvedSurahAudio(
            surahNumber = surahNumber,
            reciter = reciter,
            status = assetStatus,
            timingStatus = if (allVerified) TimingVerificationStatus.VERIFIED else TimingVerificationStatus.UNVERIFIED,
            localFile = localFile,
            rawResId = rawResId,
            assetPath = assetPath,
            timings = mergedTimings
        )
    }

    suspend fun importLocalAudioFromUri(surahNumber: Int, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "quran_audio")
            if (!dir.exists()) dir.mkdirs()
            val fileName = "surah_${surahNumber.toString().padStart(3, '0')}.mp3"
            val target = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false
            target.exists() && target.length() > 0L
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveVerifiedAyahTimings(surahNumber: Int, timings: List<AyahTiming>) = withContext(Dispatchers.IO) {
        val entities = timings.mapNotNull { t ->
            val s = t.startMs
            val e = t.endMs
            if (s != null && e != null && e > s) {
                CustomAudioTimingEntity(
                    surahNumber = surahNumber,
                    ayahNumber = t.ayahNumber,
                    startMs = s,
                    endMs = e,
                    verified = t.verified
                )
            } else null
        }
        if (entities.isNotEmpty()) {
            timingDao.upsertAll(entities)
        }
    }
}
