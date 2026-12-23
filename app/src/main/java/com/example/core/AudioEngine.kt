package com.example.core

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import com.example.data.KaraokeSong
import com.example.data.RecordingSessionMetrics
import com.example.data.VocalEffectsConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val SAMPLE_RATE = 22050
private const val TAG = "KaraokeAudioEngine"

private val SWARA_NAMES = arrayOf(
    "Sa", "re", "Re", "ga", "Ga", "Ma", "MA", "Pa", "dha", "Dha", "ni", "Ni"
)

data class LiveAudioTelemetry(
    val levelNormalized: Float = 0f,
    val levelDb: Float = -60f,
    val detectedFreqHz: Float = 0f,
    val detectedSwara: String = "--",
    val targetSwara: String = "Sa",
    val pitchErrorCents: Float = 0f,
    val inTune: Boolean = false
)

/**
 * Generates real-time Indian raga-inspired karaoke backing audio (tanpura drone,
 * tabla-style rhythmic pulse, and soft flute/harmonium guide melody) over AudioTrack.
 */
class KaraokeBackingSynth {
    @Volatile
    private var stopRequested = false

    fun stop() {
        stopRequested = true
    }

    suspend fun playLoop(
        song: KaraokeSong,
        effects: () -> VocalEffectsConfig,
        onProgressSec: (Float) -> Unit
    ) = withContext(Dispatchers.Default) {
        stopRequested = false
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Unable to initialize backing AudioTrack", e)
            return@withContext
        }

        val chunkSize = 1024
        val pcmBuffer = ShortArray(chunkSize)
        var sampleIndex = 0L
        val beatSamples = (SAMPLE_RATE * 60.0 / song.bpm.coerceAtLeast(60)).toLong()
        val melodyPattern = intArrayOf(0, 1, 2, 3, 2, 4, 3, 1, 0, 2, 4, 5, 4, 2, 1, 0)

        var phaseDroneSa = 0.0
        var phaseDronePa = 0.0
        var phaseDroneSaLow = 0.0
        var phaseMelody = 0.0
        var phaseTabla = 0.0

        try {
            audioTrack.play()
            while (isActive && !stopRequested) {
                val fx = effects()
                val transposeRatio = 2.0.pow(fx.keyShiftSemitones / 12.0)
                val baseSa = song.baseFreqHz * transposeRatio
                val freqPa = baseSa * 1.498307 // Fifth (Pa)
                val freqSaLow = baseSa * 0.5
                val volume = fx.backingVolume.coerceIn(0f, 1f)
                val guideGain = if (fx.vocalGuideEnabled) 0.16 else 0.0

                for (i in 0 until chunkSize) {
                    val globalIdx = sampleIndex + i
                    val beatNum = (globalIdx / beatSamples).toInt()
                    val posInBeat = (globalIdx % beatSamples).toDouble() / beatSamples

                    // Warm Tanpura drone
                    phaseDroneSa += 2.0 * PI * baseSa / SAMPLE_RATE
                    phaseDronePa += 2.0 * PI * freqPa / SAMPLE_RATE
                    phaseDroneSaLow += 2.0 * PI * freqSaLow / SAMPLE_RATE
                    val drone = (
                        0.10 * sin(phaseDroneSa) +
                        0.08 * sin(phaseDronePa) +
                        0.09 * sin(phaseDroneSaLow)
                    ) * (0.85 + 0.15 * sin(2.0 * PI * (globalIdx.toDouble() / (SAMPLE_RATE * 4.0))))

                    // Tabla-inspired pulse (Sam + Dha + Tin)
                    val isSam = (beatNum % 8) == 0
                    val isAccent = (beatNum % 4) == 0
                    val tablaFreq = when {
                        isSam -> 92.0
                        isAccent -> 118.0
                        beatNum % 2 == 1 -> 285.0
                        else -> 165.0
                    }
                    val env = Math.exp(-posInBeat * (if (isSam) 7.0 else 11.0))
                    phaseTabla += 2.0 * PI * tablaFreq / SAMPLE_RATE
                    val tabla = sin(phaseTabla) * env * (if (isSam) 0.28 else if (isAccent) 0.20 else 0.11)

                    // Soft bansuri-like guide melody following raga scale
                    val scaleIdx = melodyPattern[beatNum % melodyPattern.size]
                        .coerceAtMost((song.scaleSemitones.size - 1).coerceAtLeast(0))
                    val semitone = song.scaleSemitones[scaleIdx]
                    val melodyFreq = baseSa * 2.0.pow(semitone / 12.0)
                    phaseMelody += 2.0 * PI * melodyFreq / SAMPLE_RATE
                    val noteEnv = sin(posInBeat * PI).coerceIn(0.0, 1.0)
                    val melody = (sin(phaseMelody) + 0.22 * sin(phaseMelody * 2.0)) * noteEnv * guideGain

                    val raw = (drone + tabla + melody) * volume
                    val sampleInt = (raw * 24000.0).toInt().coerceIn(-32767, 32767)
                    pcmBuffer[i] = sampleInt.toShort()
                }

                sampleIndex += chunkSize
                audioTrack.write(pcmBuffer, 0, chunkSize)
                val sec = (sampleIndex.toFloat() / SAMPLE_RATE) % song.durationSec.coerceAtLeast(1)
                onProgressSec(sec)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error during backing synthesis", e)
        } finally {
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Exception) {}
        }
    }
}

/**
 * Captures real microphone input via AudioRecord, runs autocorrelation pitch detection
 * mapped to Indian Swaras, records raw PCM for real DSP post-processing (Echo, Reverb,
 * Noise Gate, Bass/Treble EQ, Voice Enhancement), saves WAV, and plays back preview.
 */
class VocalRecorderEngine(private val context: Context) {
    @Volatile
    private var recordingActive = false

    @Volatile
    private var previewActive = false

    private var lastRecordedPcm: ShortArray = ShortArray(0)
    private var lastWavFile: File? = null

    fun stopRecording() {
        recordingActive = false
    }

    fun stopPreview() {
        previewActive = false
    }

    fun hasRecording(): Boolean = lastRecordedPcm.isNotEmpty()

    fun getLastWavFile(): File? = lastWavFile

    @SuppressLint("MissingPermission")
    suspend fun recordSession(
        song: KaraokeSong,
        effects: () -> VocalEffectsConfig,
        onTelemetry: (LiveAudioTelemetry) -> Unit
    ): RecordingSessionMetrics = withContext(Dispatchers.IO) {
        recordingActive = true
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create AudioRecord", e)
            return@withContext RecordingSessionMetrics(0, 0, 0f, 0, emptyMap(), -60f, 0f, 0f)
        }

        val buffer = ShortArray(1024)
        val capturedSamples = ArrayList<Short>(SAMPLE_RATE * 30)
        val swaraCounts = mutableMapOf<String, Int>()
        val pitchHistory = ArrayList<Float>(512)

        var totalFrames = 0
        var activeFrames = 0
        var clippedFrames = 0
        var dbSum = 0.0
        var stabilityHits = 0
        val startMs = System.currentTimeMillis()

        try {
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                Log.w(TAG, "AudioRecord not initialized; returning empty metrics.")
                return@withContext RecordingSessionMetrics(0, 0, 0f, 0, emptyMap(), -60f, 0f, 0f)
            }

            recorder.startRecording()
            while (isActive && recordingActive && capturedSamples.size < SAMPLE_RATE * 180) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    val fx = effects()
                    val gateThreshold = 150 + (fx.noiseReduction * 550).toInt()
                    var sumSq = 0.0
                    var clipped = false

                    for (i in 0 until read) {
                        val s = buffer[i]
                        if (abs(s.toInt()) > 31500) clipped = true
                        sumSq += s.toDouble() * s.toDouble()
                        capturedSamples.add(s)
                    }

                    val rms = sqrt(sumSq / read)
                    val db = if (rms > 1.0) (20.0 * log10(rms / 32767.0)).toFloat().coerceIn(-60f, 0f) else -60f
                    val level = ((db + 55f) / 55f).coerceIn(0f, 1f)
                    totalFrames++
                    dbSum += db
                    if (clipped) clippedFrames++

                    val isVoiced = rms > gateThreshold
                    var freq = 0f
                    var swaraName = "--"
                    var centsErr = 0f
                    var inTune = false
                    val baseFreq = (song.baseFreqHz * 2.0.pow(fx.keyShiftSemitones / 12.0)).toFloat()

                    if (isVoiced) {
                        activeFrames++
                        freq = estimatePitchHz(buffer, read, SAMPLE_RATE)
                        if (freq in 75f..950f) {
                            pitchHistory.add(freq)
                            val midiSemitones = 12.0 * kotlin.math.ln((freq / baseFreq).toDouble()) / kotlin.math.ln(2.0)
                            val nearestSemi = Math.round(midiSemitones).toInt()
                            val normalizedSemi = ((nearestSemi % 12) + 12) % 12
                            swaraName = SWARA_NAMES[normalizedSemi]
                            swaraCounts[swaraName] = (swaraCounts[swaraName] ?: 0) + 1
                            centsErr = ((midiSemitones - nearestSemi) * 100.0).toFloat()
                            inTune = abs(centsErr) < 28f
                            if (inTune) stabilityHits++
                        }
                    }

                    onTelemetry(
                        LiveAudioTelemetry(
                            levelNormalized = level,
                            levelDb = db,
                            detectedFreqHz = freq,
                            detectedSwara = swaraName,
                            targetSwara = SWARA_NAMES[((totalFrames / 8) % song.scaleSemitones.size).let { song.scaleSemitones[it] % 12 }],
                            pitchErrorCents = centsErr,
                            inTune = inTune
                        )
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error during AudioRecord session", e)
        } finally {
            try {
                recorder.stop()
                recorder.release()
            } catch (_: Exception) {}
        }

        lastRecordedPcm = capturedSamples.toShortArray()
        val durationSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
        val avgPitch = if (pitchHistory.isNotEmpty()) pitchHistory.average().toFloat() else 0f
        val stability = if (pitchHistory.isNotEmpty()) {
            ((stabilityHits.toFloat() / pitchHistory.size) * 100f).toInt().coerceIn(0, 100)
        } else 0
        val avgDb = if (totalFrames > 0) (dbSum / totalFrames).toFloat() else -60f
        val clipRatio = if (totalFrames > 0) clippedFrames.toFloat() / totalFrames else 0f
        val activeRatio = if (totalFrames > 0) activeFrames.toFloat() / totalFrames else 0f

        RecordingSessionMetrics(
            durationSec = durationSec,
            pitchSamplesCount = pitchHistory.size,
            averagePitchHz = avgPitch,
            pitchStabilityPercent = stability,
            swaraHits = swaraCounts,
            averageVolumeDb = avgDb,
            clippedRatio = clipRatio,
            activeSingingRatio = activeRatio
        )
    }

    /**
     * Applies real DSP chain (Noise Gate, Bass/Treble EQ, Voice Enhancement saturation,
     * Echo delay line, and Comb Reverb) and returns processed PCM samples.
     */
    fun processWithEffects(raw: ShortArray, fx: VocalEffectsConfig): ShortArray {
        if (raw.isEmpty()) return raw
        val out = ShortArray(raw.size)
        val echoDelay = (SAMPLE_RATE * 0.22).toInt()
        val reverbDelay = (SAMPLE_RATE * 0.047).toInt()
        val reverbDelay2 = (SAMPLE_RATE * 0.071).toInt()

        val echoBuf = FloatArray(echoDelay)
        val revBuf1 = FloatArray(reverbDelay)
        val revBuf2 = FloatArray(reverbDelay2)

        var echoIdx = 0
        var revIdx1 = 0
        var revIdx2 = 0
        var lpState = 0f

        val gate = fx.noiseReduction * 0.025f
        val bassBoost = (fx.bassGain - 0.5f) * 0.8f
        val trebleBoost = (fx.trebleGain - 0.5f) * 0.8f
        val warmth = fx.voiceEnhancement * 0.35f
        val mixGain = 0.65f + fx.micMixLevel * 0.7f

        for (i in raw.indices) {
            var x = raw[i] / 32768f

            // Noise gate
            if (abs(x) < gate) {
                x *= 0.15f
            }

            // Simple 1-pole Bass/Treble tilt EQ
            lpState += 0.12f * (x - lpState)
            val hp = x - lpState
            var shaped = x + lpState * bassBoost + hp * trebleBoost

            // Voice enhancement soft harmonic warmth
            shaped = (shaped * (1f + warmth)) / (1f + abs(shaped) * warmth)

            // Echo delay feedback line
            val echoSample = echoBuf[echoIdx]
            echoBuf[echoIdx] = shaped + echoSample * (fx.echoAmount * 0.42f)
            echoIdx = (echoIdx + 1) % echoDelay

            // Dual comb-filter Reverb approximation
            val r1 = revBuf1[revIdx1]
            val r2 = revBuf2[revIdx2]
            revBuf1[revIdx1] = shaped + r1 * (fx.reverbAmount * 0.55f)
            revBuf2[revIdx2] = shaped + r2 * (fx.reverbAmount * 0.48f)
            revIdx1 = (revIdx1 + 1) % reverbDelay
            revIdx2 = (revIdx2 + 1) % reverbDelay2

            val wet = shaped + echoSample * (fx.echoAmount * 0.48f) + (r1 + r2) * (fx.reverbAmount * 0.25f)
            val finalSample = (wet * mixGain).coerceIn(-0.98f, 0.98f)
            out[i] = (finalSample * 32767f).toInt().toShort()
        }
        return out
    }

    suspend fun playProcessedPreview(
        fx: VocalEffectsConfig,
        onFinished: () -> Unit
    ) = withContext(Dispatchers.Default) {
        if (lastRecordedPcm.isEmpty()) {
            onFinished()
            return@withContext
        }
        previewActive = true
        val processed = processWithEffects(lastRecordedPcm, fx)
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Unable to open preview AudioTrack", e)
            onFinished()
            return@withContext
        }

        try {
            track.play()
            var offset = 0
            val step = 1024
            while (isActive && previewActive && offset < processed.size) {
                val count = (processed.size - offset).coerceAtMost(step)
                track.write(processed, offset, count)
                offset += count
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error playing preview", e)
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {}
            previewActive = false
            onFinished()
        }
    }

    suspend fun exportProcessedWav(fx: VocalEffectsConfig, songSlug: String): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                if (lastRecordedPcm.isEmpty()) {
                    return@withContext Result.failure(IllegalStateException("Record your voice first before exporting."))
                }
                val processed = processWithEffects(lastRecordedPcm, fx)
                val outDir = File(context.filesDir, "recordings").apply { mkdirs() }
                val safeSlug = songSlug.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "take" }
                val file = File(outDir, "indian_karaoke_${safeSlug}_${System.currentTimeMillis()}.wav")
                writeWavFile(file, processed, SAMPLE_RATE)
                lastWavFile = file
                Result.success(file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "WAV export failed", e)
                Result.failure(e)
            }
        }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(1.toShort()) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val bytes = ByteArray(dataSize)
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm)

        FileOutputStream(file).use { fos ->
            fos.write(header)
            fos.write(bytes)
        }
    }

    private fun estimatePitchHz(samples: ShortArray, length: Int, sampleRate: Int): Float {
        val minLag = sampleRate / 900 // ~900Hz max
        val maxLag = (sampleRate / 80).coerceAtMost(length / 2) // ~80Hz min
        if (maxLag <= minLag) return 0f

        var bestLag = -1
        var bestCorr = 0.0

        for (lag in minLag..maxLag) {
            var corr = 0.0
            var energy1 = 0.0
            var energy2 = 0.0
            val limit = length - lag
            var i = 0
            while (i < limit) {
                val a = samples[i].toDouble()
                val b = samples[i + lag].toDouble()
                corr += a * b
                energy1 += a * a
                energy2 += b * b
                i += 2
            }
            val denom = sqrt(energy1 * energy2)
            if (denom > 1.0) {
                val normalized = corr / denom
                if (normalized > bestCorr) {
                    bestCorr = normalized
                    bestLag = lag
                }
            }
        }

        return if (bestLag > 0 && bestCorr > 0.55) sampleRate.toFloat() / bestLag else 0f
    }
}
