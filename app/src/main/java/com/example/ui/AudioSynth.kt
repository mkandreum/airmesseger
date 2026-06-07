package com.example.ui

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.content.Context
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object AudioSynth {
    private const val SAMPLE_RATE = 22050

    // Synthesize and play audio in a non-blocking background thread
    suspend fun playLoginSwirl() = withContext(Dispatchers.Default) {
        val durationMs = 600
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            // Make a sweeping swirl of 3 stages: F1 to F2 to F3
            val phase = t / (durationMs / 1000.0)
            val freq = when {
                phase < 0.33 -> 440.0 + (phase * 3 * 220.0) // 440 -> 660 Hz
                phase < 0.66 -> 660.0 + ((phase - 0.33) * 3 * 220.0) // 660 -> 880 Hz
                else -> 880.0 + ((phase - 0.66) * 3 * 440.0) // 880 -> 1320 Hz
            }
            // Linear fade-in and fade-out
            val envelope = when {
                t < 0.05 -> t / 0.05
                t > (durationMs / 1000.0) - 0.08 -> ((durationMs / 1000.0) - t) / 0.08
                else -> 1.0
            }
            val angle = 2.0 * Math.PI * freq * t
            buffer[i] = (sin(angle) * 12000 * envelope).toInt().toShort()
        }
        playRawPcm(buffer)
    }

    suspend fun playMessageDing() = withContext(Dispatchers.Default) {
        val durationMs = 450
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            // Combination of C6 and E6 (sweet harmony) with exponential decay
            val freq1 = 1046.5
            val freq2 = 1318.5
            val decay = Math.exp(-6.0 * t) // Rapid decay
            val angle1 = 2.0 * Math.PI * freq1 * t
            val angle2 = 2.0 * Math.PI * freq2 * t
            
            // Compose wave
            val sampleVal = (sin(angle1) * 0.6 + sin(angle2) * 0.4) * 15000 * decay
            buffer[i] = sampleVal.toInt().toShort()
        }
        playRawPcm(buffer)
    }

    suspend fun playNudgeBuzz() = withContext(Dispatchers.Default) {
        val durationMs = 800
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            
            // Rattling mechanic noise: Dual low square frequencies modulated at 50Hz
            val baseFreq = 75.0
            val rattleFreq = if ((t * 40).toInt() % 2 == 0) baseFreq else baseFreq * 1.5
            val angle = 2.0 * Math.PI * rattleFreq * t
            
            // Create a sharp retro buzzer sound
            val rawSample = if (sin(angle) > 0) 1.0 else -1.0
            
            // Modulation to sound like a rattling mechanical phone buzzer
            val modulation = sin(2.0 * Math.PI * 18.0 * t)
            val envelope = when {
                t < 0.05 -> t / 0.05
                t > (durationMs / 1000.0) - 0.1 -> ((durationMs / 1000.0) - t) / 0.1
                else -> 1.0
            }
            
            val sampleVal = rawSample * 14000 * (0.4 + 0.6 * modulation) * envelope
            buffer[i] = sampleVal.toInt().toShort()
        }
        playRawPcm(buffer)
    }
    suspend fun playAeroNavigationClick() = withContext(Dispatchers.Default) {
        val durationMs = 120
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            // Vista/7 Navigation Click: A rapid sweep of high frequencies with steep decay
            val freq = 1600.0 - (t * 8000.0).coerceAtMost(1200.0) // 1600Hz down to 400Hz
            val decay = Math.exp(-35.0 * t) // Extremely fast decay (percussive click)
            val angle = 2.0 * Math.PI * freq * t
            buffer[i] = (sin(angle) * 10000 * decay).toInt().toShort()
        }
        playRawPcm(buffer)
    }

    suspend fun playMsnOnline() = withContext(Dispatchers.Default) {
        val durationMs = 400
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            // The famous two-tone status chime: C6 then E6 (staggered)
            val freq = if (t < 0.08) 1046.5 else 1318.5 // C6 -> E6
            val decay = if (t < 0.08) {
                Math.exp(-8.0 * t)
            } else {
                Math.exp(-6.0 * (t - 0.08))
            }
            val angle = 2.0 * Math.PI * freq * t
            buffer[i] = (sin(angle) * 14000 * decay).toInt().toShort()
        }
        playRawPcm(buffer)
    }

    suspend fun playMsnMessage() = withContext(Dispatchers.Default) {
        val durationMs = 500
        val numSamples = SAMPLE_RATE * durationMs / 1000
        val buffer = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            // Classic incoming message bell: G5 chime leading instantly to a sweet C6/E6 harmony
            val sampleVal = if (t < 0.06) {
                // Short G5 pre-tone
                val freq = 784.0
                val envelope = t / 0.06
                sin(2.0 * Math.PI * freq * t) * 12000 * envelope
            } else {
                // C6 (1046.5Hz) + E6 (1318.5Hz) with exponential decay
                val tOffset = t - 0.06
                val decay = Math.exp(-5.0 * tOffset)
                val angle1 = 2.0 * Math.PI * 1046.5 * tOffset
                val angle2 = 2.0 * Math.PI * 1318.5 * tOffset
                (sin(angle1) * 0.5 + sin(angle2) * 0.5) * 15000 * decay
            }
            buffer[i] = sampleVal.toInt().toShort()
        }
        playRawPcm(buffer)
    }
    fun playRawResource(context: Context, resId: Int) {
        try {
            val mp = MediaPlayer.create(context, resId)
            mp.setOnCompletionListener {
                it.release()
            }
            mp.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playMsnOnline(context: Context) {
        playRawResource(context, R.raw.online)
    }

    fun playMsnMessage(context: Context) {
        playRawResource(context, R.raw.newalert)
    }

    fun playNudgeBuzz(context: Context) {
        playRawResource(context, R.raw.nudge)
    }

    private fun playRawPcm(pcmData: ShortArray) {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            
            audioTrack.write(pcmData, 0, pcmData.size)
            audioTrack.play()
            
            // Release after play finishes (approximate based on data size)
            Thread {
                try {
                    val sleepTime = (pcmData.size * 1000L / SAMPLE_RATE) + 120
                    Thread.sleep(sleepTime)
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            }.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
