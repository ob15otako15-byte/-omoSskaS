package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight zero-asset procedural PCM fantasy audio engine.
 * Synthesizes crisp RPG SFX and soft ambient harmonic chords fully offline.
 */
class AudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null

    @Volatile var musicEnabled: Boolean = true
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicVolume: Float = 0.45f
    @Volatile var sfxVolume: Float = 0.75f
    @Volatile private var inBattleMusic: Boolean = false

    fun updateSettings(musicOn: Boolean, sfxOn: Boolean, musicVol: Float, sfxVol: Float) {
        musicEnabled = musicOn
        sfxEnabled = sfxOn
        musicVolume = musicVol.coerceIn(0f, 1f)
        sfxVolume = sfxVol.coerceIn(0f, 1f)
        if (!musicOn) {
            stopMusic()
        } else if (musicJob == null || musicJob?.isActive != true) {
            startMusic(inBattleMusic)
        }
    }

    fun startMusic(battleMode: Boolean = false) {
        inBattleMusic = battleMode
        if (!musicEnabled) return
        musicJob?.cancel()
        musicJob = scope.launch {
            // Soft Dorian fantasy arpeggio chords
            val menuChords = listOf(
                doubleArrayOf(220.0, 261.63, 329.63, 392.0), // Am7
                doubleArrayOf(174.61, 220.0, 261.63, 329.63), // Fmaj7
                doubleArrayOf(196.0, 246.94, 293.66, 392.0), // G
                doubleArrayOf(164.81, 196.0, 246.94, 329.63), // Em
            )
            val battleChords = listOf(
                doubleArrayOf(146.83, 220.0, 261.63, 293.66), // Dm
                doubleArrayOf(130.81, 196.0, 261.63, 311.13), // Cm
                doubleArrayOf(116.54, 174.61, 233.08, 293.66), // Bb
                doubleArrayOf(110.0, 164.81, 220.0, 277.18), // A7 feel
            )
            var chordIdx = 0
            while (isActive && musicEnabled) {
                val chords = if (inBattleMusic) battleChords else menuChords
                val chord = chords[chordIdx % chords.size]
                val durationMs = if (inBattleMusic) 1400 else 2400
                playSoftChord(chord, durationMs, musicVolume * 0.14f)
                delay((durationMs - 100).toLong().coerceAtLeast(400L))
                chordIdx++
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playTap() = playToneSequence(listOf(520.0 to 55), 0.18f)
    fun playCardSelect() = playToneSequence(listOf(420.0 to 45, 620.0 to 55), 0.22f)
    fun playCardDeploy() = playToneSequence(listOf(280.0 to 70, 440.0 to 80, 660.0 to 110), 0.28f)
    fun playHit() = playToneSequence(listOf(180.0 to 90, 110.0 to 85), 0.34f)
    fun playCrit() = playToneSequence(listOf(220.0 to 60, 520.0 to 80, 880.0 to 140), 0.38f)
    fun playHeal() = playToneSequence(listOf(440.0 to 90, 554.37 to 90, 659.25 to 140), 0.26f)
    fun playShield() = playToneSequence(listOf(330.0 to 80, 495.0 to 120), 0.24f)
    fun playChestShake() = playToneSequence(listOf(140.0 to 70, 170.0 to 70, 210.0 to 80), 0.30f)
    fun playChestOpen() = playToneSequence(listOf(293.66 to 90, 440.0 to 100, 587.33 to 120, 880.0 to 260), 0.34f)
    fun playLegendaryReveal() = playToneSequence(listOf(523.25 to 100, 659.25 to 100, 783.99 to 120, 1046.5 to 360), 0.40f)
    fun playVictory() = playToneSequence(listOf(392.0 to 120, 493.88 to 120, 587.33 to 140, 783.99 to 320), 0.35f)
    fun playDefeat() = playToneSequence(listOf(261.63 to 160, 233.08 to 160, 196.0 to 300), 0.30f)

    private fun playToneSequence(notes: List<Pair<Double, Int>>, gain: Float) {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        scope.launch {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
            if (totalSamples <= 0) return@launch
            val pcm = ShortArray(totalSamples)
            var offset = 0
            val amp = (Short.MAX_VALUE * gain * sfxVolume).toDouble().coerceAtMost(24000.0)
            for ((freq, durMs) in notes) {
                val count = (sampleRate * durMs) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-i.toDouble() / (count * 0.45))
                    val wave = 0.72 * sin(2.0 * PI * freq * t) + 0.28 * sin(4.0 * PI * freq * t)
                    pcm[offset + i] = (wave * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }
            writePcm(pcm, sampleRate)
        }
    }

    private fun playSoftChord(freqs: DoubleArray, durationMs: Int, gain: Float) {
        if (!musicEnabled || musicVolume <= 0.01f) return
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(count)
        val amp = (Short.MAX_VALUE * gain).toDouble() / freqs.size.coerceAtLeast(1)
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val fadeIn = (progress / 0.12).coerceAtMost(1.0)
            val fadeOut = ((1.0 - progress) / 0.25).coerceAtMost(1.0)
            val env = fadeIn * fadeOut
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            pcm[i] = (sum * env * amp).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(pcm, sampleRate)
    }

    private fun writePcm(pcm: ShortArray, sampleRate: Int) {
        try {
            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(bufferBytes.coerceAtLeast(4096))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 30L)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // Safe fallback on headless or muted audio environments
        }
    }

    fun release() {
        stopMusic()
    }
}
