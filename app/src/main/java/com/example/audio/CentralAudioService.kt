package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.core.model.AudioAssetStatus
import com.example.core.model.AyahTiming
import com.example.core.model.TimingVerificationStatus
import com.example.data.repo.QuranRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class SmartAudioMode(val labelFa: String) {
    RECITING("پخش تلاوت: قرآن ۱۰۰٪ • موسیقی ۰٪ • افکت ۵٪"),
    POST_AYAH("پس از آیه: موسیقی ۲٪ • افکت ۱۵٪"),
    TRANSITION_TO_NEXT("آماده آیه بعد: قطع فوری موسیقی")
}

enum class QuranPlaybackStatus {
    IDLE,
    PLAYING,
    PAUSED,
    AYAH_COMPLETED,
    ASSET_MISSING,
    ERROR
}

data class AudioPlayerState(
    val surahNumber: Int? = null,
    val currentAyahNumber: Int = 1,
    val playbackStatus: QuranPlaybackStatus = QuranPlaybackStatus.IDLE,
    val audioAssetStatus: AudioAssetStatus = AudioAssetStatus.MISSING_ASSET,
    val timingStatus: TimingVerificationStatus = TimingVerificationStatus.UNVERIFIED,
    val smartMode: SmartAudioMode = SmartAudioMode.POST_AYAH,
    val reciterName: String = "حنانه خلفی",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val ayahFinishedForStage: Boolean = false,
    val effectiveQuranVol: Float = 1.0f,
    val effectiveMusicVol: Float = 0.02f,
    val effectiveSfxVol: Float = 0.15f,
    val statusMessageFa: String = "آماده پخش تلاوت"
)

class CentralAudioService(
    private val context: Context,
    private val quranRepository: QuranRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var preparedSurahNumber: Int? = null
    private var monitorJob: Job? = null
    private var fadeJob: Job? = null
    private var currentTimings: List<AyahTiming> = emptyList()

    private var parentQuranVolPercent = 100
    private var parentMusicVolPercent = 2
    private var parentSfxVolPercent = 15

    fun applyParentVolumePreferences(quranPercent: Int, musicPercent: Int, sfxPercent: Int) {
        parentQuranVolPercent = quranPercent.coerceIn(0, 100)
        parentMusicVolPercent = musicPercent.coerceIn(0, 100)
        parentSfxVolPercent = sfxPercent.coerceIn(0, 100)
        applySmartMode(_state.value.smartMode)
    }

    /**
     * Plays ONLY the requested single Ayah [ayahNumber] of [surahNumber].
     * - If [forceRestartAyah] is true (e.g. when child loses/burns in the game and retries),
     *   it seeks right back to startMs of [ayahNumber] and replays it!
     * - Stops automatically when reaching endMs of [ayahNumber], never bleeding into the next Ayah!
     */
    suspend fun prepareAndPlayAyah(
        surahNumber: Int,
        ayahNumber: Int,
        preserveIfSameSurahAndAyah: Boolean = true
    ) {
        val cur = _state.value
        if (preserveIfSameSurahAndAyah &&
            cur.surahNumber == surahNumber &&
            cur.currentAyahNumber == ayahNumber &&
            cur.playbackStatus == QuranPlaybackStatus.PLAYING
        ) {
            return
        }

        val resolved = quranRepository.resolveAudioForSurah(surahNumber)
        currentTimings = resolved.timings
        val ayahTiming = currentTimings.find { it.ayahNumber == ayahNumber }

        if (resolved.status == AudioAssetStatus.MISSING_ASSET) {
            releasePlayerOnly()
            applySmartMode(SmartAudioMode.POST_AYAH)
            _state.update {
                it.copy(
                    surahNumber = surahNumber,
                    currentAyahNumber = ayahNumber,
                    playbackStatus = QuranPlaybackStatus.ASSET_MISSING,
                    audioAssetStatus = AudioAssetStatus.MISSING_ASSET,
                    timingStatus = resolved.timingStatus,
                    reciterName = resolved.reciter,
                    positionMs = 0L,
                    durationMs = 0L,
                    ayahFinishedForStage = false,
                    statusMessageFa = "فایل صوتی تلاوت حنانه خلفی برای این سوره یافت نشد."
                )
            }
            return
        }

        applySmartMode(SmartAudioMode.TRANSITION_TO_NEXT)

        try {
            val mp = if (preparedSurahNumber == surahNumber && mediaPlayer != null) {
                mediaPlayer!!
            } else {
                releasePlayerOnly()
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    when {
                        resolved.localFile != null -> setDataSource(resolved.localFile.absolutePath)
                        resolved.rawResId != 0 -> {
                            val afd = context.resources.openRawResourceFd(resolved.rawResId)
                            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            afd.close()
                        }
                        resolved.assetPath != null -> {
                            val afd = context.assets.openFd(resolved.assetPath)
                            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            afd.close()
                        }
                    }
                    prepare()
                }.also {
                    mediaPlayer = it
                    preparedSurahNumber = surahNumber
                }
            }

            val startSeek = if (ayahTiming?.startMs != null) {
                ayahTiming.startMs.toInt().coerceIn(0, (mp.duration - 200).coerceAtLeast(0))
            } else {
                0
            }

            val qVol = parentQuranVolPercent / 100f
            mp.setVolume(qVol, qVol)
            mp.seekTo(startSeek)
            mp.start()

            applySmartMode(SmartAudioMode.RECITING)
            _state.update {
                it.copy(
                    surahNumber = surahNumber,
                    currentAyahNumber = ayahNumber,
                    playbackStatus = QuranPlaybackStatus.PLAYING,
                    audioAssetStatus = resolved.status,
                    timingStatus = resolved.timingStatus,
                    reciterName = resolved.reciter,
                    positionMs = startSeek.toLong(),
                    durationMs = (ayahTiming?.endMs ?: mp.duration.toLong()),
                    ayahFinishedForStage = false,
                    statusMessageFa = "در حال پخش آیه $ayahNumber با صدای ${resolved.reciter}"
                )
            }
            startMonitorLoop(ayahTiming)
        } catch (e: Exception) {
            releasePlayerOnly()
            applySmartMode(SmartAudioMode.POST_AYAH)
            _state.update {
                it.copy(
                    surahNumber = surahNumber,
                    currentAyahNumber = ayahNumber,
                    playbackStatus = QuranPlaybackStatus.ERROR,
                    audioAssetStatus = resolved.status,
                    timingStatus = resolved.timingStatus,
                    ayahFinishedForStage = false,
                    statusMessageFa = "خطا در پخش فایل صوتی: ${e.localizedMessage ?: "نامعتبر"}"
                )
            }
        }
    }

    fun replayCurrentAyahFromStart() {
        val cur = _state.value
        val sNum = cur.surahNumber ?: return
        scope.launch {
            prepareAndPlayAyah(sNum, cur.currentAyahNumber, preserveIfSameSurahAndAyah = false)
        }
    }

    fun pauseForExit() {
        monitorJob?.cancel()
        runCatching {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        }
        applySmartMode(SmartAudioMode.POST_AYAH)
        _state.update {
            if (it.playbackStatus == QuranPlaybackStatus.PLAYING) {
                it.copy(playbackStatus = QuranPlaybackStatus.PAUSED, statusMessageFa = "تلاوت متوقف شد")
            } else it
        }
    }

    private fun startMonitorLoop(ayahTiming: AyahTiming?) {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (true) {
                val mp = mediaPlayer ?: break
                val isPlaying = runCatching { mp.isPlaying }.getOrDefault(false)
                if (!isPlaying && _state.value.playbackStatus == QuranPlaybackStatus.PLAYING) {
                    onAyahFinished()
                    break
                }
                val pos = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L)
                _state.update { it.copy(positionMs = pos) }

                val endMs = ayahTiming?.endMs
                if (endMs != null && pos >= endMs) {
                    runCatching { mp.pause() }
                    onAyahFinished()
                    break
                }
                delay(50)
            }
        }
    }

    private fun onAyahFinished() {
        applySmartMode(SmartAudioMode.POST_AYAH)
        _state.update {
            it.copy(
                playbackStatus = QuranPlaybackStatus.AYAH_COMPLETED,
                ayahFinishedForStage = true,
                statusMessageFa = "تلاوت آیه ${_state.value.currentAyahNumber} به پایان رسید."
            )
        }
    }

    fun confirmAyahReadWhenAssetMissing() {
        val cur = _state.value
        if (cur.playbackStatus == QuranPlaybackStatus.ASSET_MISSING ||
            cur.playbackStatus == QuranPlaybackStatus.ERROR
        ) {
            applySmartMode(SmartAudioMode.POST_AYAH)
            _state.update {
                it.copy(
                    ayahFinishedForStage = true,
                    statusMessageFa = "قرائت آیه ${cur.currentAyahNumber} تأیید شد."
                )
            }
        }
    }

    fun togglePauseResume() {
        val mp = mediaPlayer ?: return
        val cur = _state.value
        if (cur.playbackStatus == QuranPlaybackStatus.PLAYING) {
            runCatching { mp.pause() }
            monitorJob?.cancel()
            applySmartMode(SmartAudioMode.POST_AYAH)
            _state.update { it.copy(playbackStatus = QuranPlaybackStatus.PAUSED, statusMessageFa = "تلاوت متوقف شد") }
        } else if (cur.playbackStatus == QuranPlaybackStatus.PAUSED) {
            applySmartMode(SmartAudioMode.RECITING)
            runCatching { mp.start() }
            _state.update { it.copy(playbackStatus = QuranPlaybackStatus.PLAYING, statusMessageFa = "ادامه پخش آیه ${cur.currentAyahNumber}") }
            val timing = currentTimings.find { it.ayahNumber == cur.currentAyahNumber }
            startMonitorLoop(timing)
        } else if (cur.playbackStatus == QuranPlaybackStatus.AYAH_COMPLETED) {
            replayCurrentAyahFromStart()
        }
    }

    fun repeatCurrentAyah() {
        replayCurrentAyahFromStart()
    }

    fun playSoftSfx(isSuccess: Boolean) {
        val cur = _state.value
        if (cur.playbackStatus == QuranPlaybackStatus.PLAYING) return
        val vol = cur.effectiveSfxVol
        if (vol <= 0.01f) return

        scope.launch(Dispatchers.Default) {
            playSynthesizedTone(
                freqHz = if (isSuccess) 680.0 else 240.0,
                durationMs = if (isSuccess) 150 else 130,
                amplitude = (vol * 0.35f).coerceIn(0.01f, 0.25f)
            )
        }
    }

    private fun applySmartMode(mode: SmartAudioMode) {
        fadeJob?.cancel()
        val targetQuran = when (mode) {
            SmartAudioMode.RECITING -> parentQuranVolPercent / 100f
            SmartAudioMode.POST_AYAH -> 0f
            SmartAudioMode.TRANSITION_TO_NEXT -> parentQuranVolPercent / 100f
        }
        val targetMusic = when (mode) {
            SmartAudioMode.RECITING -> 0f
            SmartAudioMode.POST_AYAH -> (parentMusicVolPercent / 100f).coerceIn(0f, 0.20f)
            SmartAudioMode.TRANSITION_TO_NEXT -> 0f
        }
        val targetSfx = when (mode) {
            SmartAudioMode.RECITING -> (parentSfxVolPercent / 100f * 0.33f).coerceAtMost(0.05f)
            SmartAudioMode.POST_AYAH -> (parentSfxVolPercent / 100f).coerceIn(0f, 0.30f)
            SmartAudioMode.TRANSITION_TO_NEXT -> 0.02f
        }

        if (mode == SmartAudioMode.TRANSITION_TO_NEXT) {
            _state.update {
                it.copy(
                    smartMode = mode,
                    effectiveQuranVol = targetQuran,
                    effectiveMusicVol = 0f,
                    effectiveSfxVol = targetSfx
                )
            }
            return
        }

        val startMusic = _state.value.effectiveMusicVol
        val startSfx = _state.value.effectiveSfxVol
        fadeJob = scope.launch {
            val steps = 8
            for (i in 1..steps) {
                val t = i / steps.toFloat()
                val m = startMusic + (targetMusic - startMusic) * t
                val s = startSfx + (targetSfx - startSfx) * t
                _state.update {
                    it.copy(
                        smartMode = mode,
                        effectiveQuranVol = targetQuran,
                        effectiveMusicVol = m,
                        effectiveSfxVol = s
                    )
                }
                delay(35)
            }
        }
    }

    private fun playSynthesizedTone(freqHz: Double, durationMs: Int, amplitude: Float) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val buffer = ShortArray(count)
            for (i in 0 until count) {
                val env = 1.0 - (i.toDouble() / count)
                val sample = sin(2.0 * PI * freqHz * i / sampleRate) * env * amplitude * Short.MAX_VALUE
                buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuf, buffer.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
        }
    }

    private fun releasePlayerOnly() {
        monitorJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        preparedSurahNumber = null
    }

    fun release() {
        fadeJob?.cancel()
        releasePlayerOnly()
    }
}
