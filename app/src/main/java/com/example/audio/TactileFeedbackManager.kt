package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundKeyType {
    NUMBER,
    OPERATOR,
    EQUALS,
    UTILITY
}

enum class HapticType {
    KEY_PRESS,
    CONFIRM,
    REJECT,
    TOGGLE,
    TICK
}

val LocalTactileFeedback = staticCompositionLocalOf<TactileFeedbackManager?> { null }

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

    private val soundLock = Any()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundPool: SoundPool? = null
    private val soundIds = ConcurrentHashMap<SoundKeyType, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var pendingPreviewKeyType: SoundKeyType? = null

    @Volatile
    private var isInitStarted = false

    @Volatile
    private var isReleased = false

    private var lastStreamId: Int = 0
    private var lastClickTimestampMs: Long = 0L

    @Volatile
    var isSoundEnabled: Boolean = false
        set(value) {
            val wasEnabled = field
            field = value
            if (value) {
                ensureSoundPoolInitializedAsync()
            } else if (wasEnabled) {
                synchronized(soundLock) {
                    pendingPreviewKeyType = null
                }
            }
        }
    var isHapticsEnabled: Boolean = true

    internal fun hasPendingPreview(): Boolean = synchronized(soundLock) {
        pendingPreviewKeyType != null
    }

    internal fun ensureSoundPoolInitializedAsync() {
        synchronized(soundLock) {
            if (isInitStarted || isReleased) return
            isInitStarted = true
        }
        ioScope.launch {
            initSoundPool()
        }
    }

    private fun initSoundPool() {
        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(MAX_CONCURRENT_STREAMS)
                .setAudioAttributes(audioAttributes)
                .build().apply {
                    setOnLoadCompleteListener { _, sampleId, status ->
                        if (status == 0) {
                            loadedSampleIds.add(sampleId)
                            val pendingToPlay = synchronized(soundLock) {
                                val pending = pendingPreviewKeyType
                                if (pending != null && soundIds[pending] == sampleId && !isReleased) {
                                    pendingPreviewKeyType = null
                                    pending
                                } else {
                                    null
                                }
                            }
                            if (pendingToPlay != null) {
                                playSoundInternal(pendingToPlay)
                            }
                        }
                    }
                }

            synchronized(soundLock) {
                if (isReleased) {
                    pool.release()
                    return
                }
                soundPool = pool
            }

            // Synthesize and load custom mechanical thock click sounds off the main thread
            val cacheDir = context.cacheDir
            SoundKeyType.entries.forEach { keyType ->
                if (isReleased) return
                val soundFile = File(cacheDir, "click_${keyType.name.lowercase()}.wav")
                if (!soundFile.exists() || soundFile.length() == 0L) {
                    generateWavFile(soundFile, keyType)
                }
                val loadedId = synchronized(soundLock) {
                    val id = soundPool?.load(soundFile.absolutePath, 1)
                    if (id != null && id > 0) {
                        soundIds[keyType] = id
                    }
                    id
                }
                if (loadedId != null && loadedId > 0 && loadedSampleIds.contains(loadedId)) {
                    val pendingToPlay = synchronized(soundLock) {
                        if (pendingPreviewKeyType == keyType && !isReleased) {
                            pendingPreviewKeyType = null
                            keyType
                        } else {
                            null
                        }
                    }
                    if (pendingToPlay != null) {
                        playSoundInternal(pendingToPlay)
                    }
                }
            }
        } catch (_: Exception) {
            // SoundPool initialization failure handled gracefully
        }
    }

    /**
     * Plays differentiated mechanical click sound based on key type when app sound preference is enabled.
     */
    fun playClickSound(keyType: SoundKeyType) {
        if (!isSoundEnabled) return
        playSoundInternal(keyType)
    }

    /**
     * Narrowly scoped preview click used exclusively when the user explicitly toggles Sound Effects ON in Settings.
     * Bypasses only the in-memory app preference race before DataStore propagates and queues playback if SoundPool
     * is still synthesizing or loading samples asynchronously on cold start.
     */
    fun previewClickSound(keyType: SoundKeyType = SoundKeyType.NUMBER) {
        val readyNow = synchronized(soundLock) {
            if (isReleased) return
            val existingId = soundIds[keyType]
            if (existingId != null && loadedSampleIds.contains(existingId)) {
                pendingPreviewKeyType = null
                true
            } else {
                pendingPreviewKeyType = keyType
                false
            }
        }
        ensureSoundPoolInitializedAsync()
        if (readyNow) {
            playSoundInternal(keyType)
        }
    }

    private fun playSoundInternal(keyType: SoundKeyType) {
        ensureSoundPoolInitializedAsync()
        val soundId = soundIds[keyType] ?: return
        if (!loadedSampleIds.contains(soundId)) return
        val pool = soundPool ?: return
        try {
            val nowMs = SystemClock.elapsedRealtime()
            if (lastClickTimestampMs > 0L && (nowMs - lastClickTimestampMs) < MIN_CLICK_INTERVAL_MS) {
                return
            }
            lastClickTimestampMs = nowMs

            // Stop previous click stream before playing the next so rapid input never stacks loudly
            if (lastStreamId != 0) {
                pool.stop(lastStreamId)
            }
            val volume = resolvePlaybackVolume(keyType)
            lastStreamId = pool.play(soundId, volume, volume, 1, 0, 1.0f)
        } catch (_: Exception) {
            // Audio error handled silently
        }
    }

    /**
     * Performs semantic, physical haptic feedback respecting both the app preference
     * and Android's global system touch-feedback setting (never uses FLAG_IGNORE_GLOBAL_SETTING).
     */
    fun performHaptic(view: View? = null, type: HapticType = HapticType.KEY_PRESS) {
        if (!isHapticsEnabled) return
        performHapticInternal(view, type)
    }

    /**
     * Narrowly scoped preview pulse used exclusively when the user explicitly toggles Haptic Feedback ON in Settings.
     * Bypasses only the in-memory app preference race while strictly honoring Android system haptic settings.
     */
    fun previewHaptic(view: View? = null) {
        performHapticInternal(view, HapticType.CONFIRM)
    }

    private fun performHapticInternal(view: View?, type: HapticType) {
        try {
            if (view != null) {
                view.performHapticFeedback(resolveFeedbackConstant(type))
                return
            }
            val vib = vibrator ?: return
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (type) {
                    HapticType.KEY_PRESS, HapticType.TOGGLE -> VibrationEffect.EFFECT_CLICK
                    HapticType.TICK -> VibrationEffect.EFFECT_TICK
                    HapticType.CONFIRM -> VibrationEffect.EFFECT_CLICK
                    HapticType.REJECT -> VibrationEffect.EFFECT_DOUBLE_CLICK
                }
                VibrationEffect.createPredefined(effectId)
            } else {
                val durationMs = when (type) {
                    HapticType.TICK -> 10L
                    HapticType.REJECT -> 25L
                    else -> 15L
                }
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attributes = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                vib.vibrate(effect, attributes)
            } else {
                vib.vibrate(effect)
            }
        } catch (_: Exception) {
            // Haptics handled gracefully
        }
    }

    fun release() {
        try {
            synchronized(soundLock) {
                isReleased = true
                pendingPreviewKeyType = null
                soundPool?.release()
                soundPool = null
                soundIds.clear()
                loadedSampleIds.clear()
            }
            ioScope.cancel()
        } catch (_: Exception) {
            // Cleanup error
        }
    }

    companion object {
        /** Centralized, restrained mechanical click gain (noticeably calmer than legacy 0.85f). */
        const val MECHANICAL_CLICK_VOLUME: Float = 0.24f

        /** Cap concurrent streams to avoid amplitude stacking during rapid key presses. */
        internal const val MAX_CONCURRENT_STREAMS: Int = 2

        /** Minimum spacing between consecutive click sounds to prevent double-triggered bursts. */
        internal const val MIN_CLICK_INTERVAL_MS: Long = 18L

        internal fun resolvePlaybackVolume(keyType: SoundKeyType): Float {
            return when (keyType) {
                SoundKeyType.NUMBER -> MECHANICAL_CLICK_VOLUME
                SoundKeyType.OPERATOR -> (MECHANICAL_CLICK_VOLUME + 0.02f).coerceAtMost(0.35f)
                SoundKeyType.EQUALS -> (MECHANICAL_CLICK_VOLUME + 0.04f).coerceAtMost(0.35f)
                SoundKeyType.UTILITY -> (MECHANICAL_CLICK_VOLUME - 0.02f).coerceAtLeast(0.15f)
            }
        }

        // Runtime-guarded via sdkInt (defaulting to Build.VERSION.SDK_INT); parameter stays injectable for multi-API unit tests.
        @SuppressLint("InlinedApi")
        internal fun resolveFeedbackConstant(
            type: HapticType,
            sdkInt: Int = Build.VERSION.SDK_INT
        ): Int {
            return when (type) {
                HapticType.KEY_PRESS -> {
                    if (sdkInt >= Build.VERSION_CODES.O_MR1) {
                        HapticFeedbackConstants.KEYBOARD_PRESS
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    }
                }
                HapticType.CONFIRM -> {
                    if (sdkInt >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.CONTEXT_CLICK
                    }
                }
                HapticType.REJECT -> {
                    if (sdkInt >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.REJECT
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                }
                HapticType.TOGGLE -> HapticFeedbackConstants.CONTEXT_CLICK
                HapticType.TICK -> HapticFeedbackConstants.CLOCK_TICK
            }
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
