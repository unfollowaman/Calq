package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundKeyType {
    NUMBER,
    OPERATOR,
    EQUALS,
    UTILITY
}

class TactileFeedbackManager(private val context: Context) {

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundKeyType, Int>()
    private var isLoaded = false

    var isSoundEnabled: Boolean = true
    var isHapticsEnabled: Boolean = true

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(audioAttributes)
                .build().apply {
                    setOnLoadCompleteListener { _, _, status ->
                        if (status == 0) {
                            isLoaded = true
                        }
                    }
                }

            // Synthesize and load custom mechanical thock click sounds
            val cacheDir = context.cacheDir
            SoundKeyType.values().forEach { keyType ->
                val soundFile = File(cacheDir, "click_${keyType.name.lowercase()}.wav")
                if (!soundFile.exists() || soundFile.length() == 0L) {
                    generateWavFile(soundFile, keyType)
                }
                soundPool?.load(soundFile.absolutePath, 1)?.let { id ->
                    soundIds[keyType] = id
                }
            }
        } catch (e: Exception) {
            // SoundPool initialization failure handled gracefully
        }
    }

    /**
     * Plays differentiated mechanical click sound based on key type
     */
    fun playClickSound(keyType: SoundKeyType) {
        if (!isSoundEnabled) return
        val soundId = soundIds[keyType] ?: return
        try {
            soundPool?.play(soundId, 0.85f, 0.85f, 1, 0, 1.0f)
        } catch (e: Exception) {
            // Audio error handled silently
        }
    }

    /**
     * Performs subtle, physical haptic feedback
     */
    fun performHaptic(view: View? = null) {
        if (!isHapticsEnabled) return
        try {
            if (view != null) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_PRESS)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15L)
            }
        } catch (e: Exception) {
            // Haptics handled gracefully
        }
    }

    fun release() {
        try {
            soundPool?.release()
            soundPool = null
        } catch (e: Exception) {
            // Cleanup error
        }
    }

    /**
     * Generates a 16-bit PCM Mono WAV file synthesizing tactile mechanical key clicks
     */
    private fun generateWavFile(file: File, keyType: SoundKeyType) {
        val sampleRate = 44100
        val durationMs = when (keyType) {
            SoundKeyType.NUMBER -> 28
            SoundKeyType.OPERATOR -> 35
            SoundKeyType.EQUALS -> 42
            SoundKeyType.UTILITY -> 24
        }
        val totalSamples = (sampleRate * (durationMs / 1000.0)).toInt()

        val baseFreq = when (keyType) {
            SoundKeyType.NUMBER -> 740.0 // snappy tactile switch
            SoundKeyType.OPERATOR -> 510.0 // slightly lower thock
            SoundKeyType.EQUALS -> 980.0 // distinct crisp latch snap
            SoundKeyType.UTILITY -> 620.0 // lighter tactile click
        }

        val pcmData = ByteArray(totalSamples * 2)
        val byteBuffer = ByteBuffer.wrap(pcmData).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / totalSamples

            // Rapid exponential decay envelope
            val decayRate = when (keyType) {
                SoundKeyType.NUMBER -> 120.0
                SoundKeyType.OPERATOR -> 90.0
                SoundKeyType.EQUALS -> 80.0
                SoundKeyType.UTILITY -> 140.0
            }
            val envelope = exp(-decayRate * t)

            // Primary tone + harmonic + slight tactile transient impulse
            val primary = sin(2.0 * PI * baseFreq * t)
            val harmonic = 0.45 * sin(2.0 * PI * (baseFreq * 1.62) * t)
            val clickImpulse = if (i < (sampleRate * 0.003)) (1.0 - (i / (sampleRate * 0.003))) * 0.3 else 0.0

            val sampleVal = ((primary + harmonic + clickImpulse) * envelope * 0.75).coerceIn(-1.0, 1.0)
            val shortVal = (sampleVal * Short.MAX_VALUE).toInt().toShort()
            byteBuffer.putShort(shortVal)
        }

        FileOutputStream(file).use { fos ->
            writeWavHeader(fos, totalSamples * 2, sampleRate)
            fos.write(pcmData)
        }
    }

    private fun writeWavHeader(out: FileOutputStream, dataLength: Int, sampleRate: Int) {
        val totalDataLen = dataLength + 36
        val byteRate = sampleRate * 2 // 1 channel * 16 bits / 8
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16 // Subchunk1Size for PCM
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // AudioFormat 1 = PCM
        header[21] = 0
        header[22] = 1 // Mono (1 channel)
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = 2 // BlockAlign
        header[33] = 0
        header[34] = 16 // BitsPerSample
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (dataLength and 0xff).toByte()
        header[41] = ((dataLength shr 8) and 0xff).toByte()
        header[42] = ((dataLength shr 16) and 0xff).toByte()
        header[43] = ((dataLength shr 24) and 0xff).toByte()

        out.write(header, 0, 44)
    }
}
