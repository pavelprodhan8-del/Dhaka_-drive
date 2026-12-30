package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time PCM AudioTrack synthesizer delivering:
 * - Authentic RPM-reactive 4-cylinder driving engine sound with 5 automatic gear shifts & turbo nitro roar
 * - Real dual-tone automotive shell car horn (408 Hz + 512 Hz harmonic brass timbre, continuous while held!)
 * - Realistic tire screech / brake hiss
 * - Realistic crash crunch impact, coin chime, refuel ding & alternating two-tone police siren
 */
class GameAudio(private val context: Context) {

    private val sampleRate = 22050
    private val bufferSamples = 512
    @Volatile private var running = false
    private var audioThread: Thread? = null

    // Real-time vehicle audio inputs
    @Volatile private var soundEnabled = true
    @Volatile private var engineActive = false
    @Volatile private var speedKmh = 0f
    @Volatile private var gasHeld = false
    @Volatile private var brakeHeld = false
    @Volatile private var nitroHeld = false
    @Volatile private var hornHeld = false
    @Volatile private var hornPulseTimer = 0f
    @Volatile private var policeChaseActive = false

    // One-shot effect triggers
    @Volatile private var crashTimer = 0f
    @Volatile private var coinTimer = 0f
    @Volatile private var refuelTimer = 0f
    @Volatile private var sirenBurstTimer = 0f

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun startEngineAudio() {
        if (running) return
        running = true
        engineActive = true
        audioThread = Thread(::audioLoop, "DhakaDriveAudio").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY - 1
            start()
        }
    }

    fun stopEngineAudio() {
        engineActive = false
        hornHeld = false
        running = false
        try {
            audioThread?.join(150)
        } catch (_: InterruptedException) {
        }
        audioThread = null
    }

    fun updateDrivingState(
        speedKmh: Float,
        gasPressed: Boolean,
        brakePressed: Boolean,
        nitroPressed: Boolean,
        policeChase: Boolean,
        soundEnabled: Boolean,
        isPaused: Boolean,
    ) {
        this.speedKmh = speedKmh
        this.gasHeld = gasPressed
        this.brakeHeld = brakePressed
        this.nitroHeld = nitroPressed
        this.policeChaseActive = policeChase
        this.soundEnabled = soundEnabled
        this.engineActive = !isPaused && soundEnabled
    }

    fun setHornHeld(held: Boolean, soundEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        this.hornHeld = held
    }

    /** Short double-tap toot fallback */
    fun playHorn(soundEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        hornPulseTimer = 0.28f
    }

    fun playCoin(soundEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        if (soundEnabled) coinTimer = 0.14f
    }

    fun playPoliceAlert(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        if (soundEnabled) sirenBurstTimer = 0.70f
        vibrate(vibrationEnabled, 140L)
    }

    fun playCrash(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        if (soundEnabled) crashTimer = 0.34f
        vibrate(vibrationEnabled, 210L)
    }

    fun playRefuel(soundEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        if (soundEnabled) refuelTimer = 0.35f
    }

    fun playWin(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        this.soundEnabled = soundEnabled
        if (soundEnabled) coinTimer = 0.45f
        vibrate(vibrationEnabled, 220L)
    }

    private fun vibrate(enabled: Boolean, durationMs: Long) {
        if (!enabled) return
        try {
            val vib = vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    private fun audioLoop() {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(bufferSamples * 4)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            return
        }

        val samples = ShortArray(bufferSamples)
        val dt = 1.0 / sampleRate
        val twoPi = 2.0 * PI
        val rng = Random(7)

        var enginePhase = 0.0
        var subPhase = 0.0
        var nitroPhase = 0.0
        var hornPhaseA = 0.0
        var hornPhaseB = 0.0
        var sirenPhase = 0.0
        var chimePhase = 0.0
        var screechPhase = 0.0
        var globalTime = 0.0
        var smoothedRpmFreq = 58.0
        var smoothedNoise = 0.0

        try {
            track.play()
            while (running) {
                val enSound = soundEnabled
                val enEngine = engineActive
                val spd = speedKmh.toDouble()
                val gas = gasHeld
                val brk = brakeHeld
                val nos = nitroHeld && gas && spd > 10.0

                // Realistic 5-gear RPM sawtooth curve mapped from speedKmh
                val gearFreq = when {
                    spd < 38.0 -> 54.0 + (spd / 38.0) * 62.0
                    spd < 78.0 -> 70.0 + ((spd - 38.0) / 40.0) * 66.0
                    spd < 126.0 -> 82.0 + ((spd - 78.0) / 48.0) * 70.0
                    spd < 185.0 -> 92.0 + ((spd - 126.0) / 59.0) * 74.0
                    else -> 108.0 + ((spd - 185.0) / 140.0) * 72.0
                }
                val targetFreq = gearFreq + (if (gas) 12.0 else 0.0) + (if (nos) 28.0 else 0.0)

                for (i in 0 until bufferSamples) {
                    globalTime += dt
                    var mix = 0.0

                    if (enSound) {
                        // Smooth engine RPM transition
                        smoothedRpmFreq += (targetFreq - smoothedRpmFreq) * 0.0028

                        // 1. Real 4-Cylinder Engine Rumble + Harmonics
                        if (enEngine) {
                            enginePhase += twoPi * smoothedRpmFreq * dt
                            subPhase += twoPi * (smoothedRpmFreq * 0.5) * dt
                            if (enginePhase > twoPi) enginePhase -= twoPi
                            if (subPhase > twoPi) subPhase -= twoPi

                            val rawEngine =
                                sin(subPhase) * 0.38 +
                                    sin(enginePhase) * 0.42 +
                                    sin(enginePhase * 2.0) * 0.28 +
                                    sin(enginePhase * 3.0) * 0.14 +
                                    sin(enginePhase * 4.0) * 0.07

                            // Intake / road rumble filtered noise
                            val n = (rng.nextDouble() * 2.0 - 1.0)
                            smoothedNoise = smoothedNoise * 0.90 + n * 0.10

                            val engGain = 0.09 +
                                (if (gas) 0.11 else 0.0) +
                                (spd / 260.0).coerceIn(0.0, 0.10)
                            mix += (rawEngine * 0.72 + smoothedNoise * (0.28 + spd / 400.0)) * engGain

                            // Nitro turbo whine + jet exhaust rush
                            if (nos) {
                                nitroPhase += twoPi * (620.0 + spd * 2.4) * dt
                                if (nitroPhase > twoPi) nitroPhase -= twoPi
                                mix += (sin(nitroPhase) * 0.08 + smoothedNoise * 0.24)
                            }

                            // Tire screech when braking hard above 32 km/h
                            if (brk && spd > 32.0) {
                                screechPhase += twoPi * (1480.0 + sin(globalTime * 22.0) * 55.0) * dt
                                if (screechPhase > twoPi) screechPhase -= twoPi
                                val brkGain = ((spd - 32.0) / 140.0).coerceIn(0.05, 0.16)
                                mix += (sin(screechPhase) * 0.55 + n * 0.45) * brkGain
                            }
                        }

                        // 2. Real Dual-Tone Shell Automotive Horn (Classic F-A Toyota/Sedan Horn!)
                        val hornOn = hornHeld || hornPulseTimer > 0f
                        if (hornPulseTimer > 0f) hornPulseTimer = (hornPulseTimer - dt.toFloat()).coerceAtLeast(0f)
                        if (hornOn) {
                            // Classic dual automotive shell tones: ~408 Hz & ~512 Hz with rich brass harmonics
                            hornPhaseA += twoPi * 408.0 * dt
                            hornPhaseB += twoPi * 512.0 * dt
                            if (hornPhaseA > twoPi) hornPhaseA -= twoPi
                            if (hornPhaseB > twoPi) hornPhaseB -= twoPi
                            val toneA = sin(hornPhaseA) + 0.45 * sin(hornPhaseA * 2.0) + 0.28 * sin(hornPhaseA * 3.0) + 0.14 * sin(hornPhaseA * 4.0)
                            val toneB = sin(hornPhaseB) + 0.42 * sin(hornPhaseB * 2.0) + 0.25 * sin(hornPhaseB * 3.0) + 0.12 * sin(hornPhaseB * 4.0)
                            // Soft brass saturation clipping makes it sound genuinely like a real metallic car horn!
                            val brass = ((toneA + toneB) * 0.38).coerceIn(-0.95, 0.95)
                            mix += brass * 0.52
                        }

                        // 3. Police Hi-Lo Two-Tone Siren (alternating 660Hz <-> 880Hz)
                        val sirenOn = policeChaseActive || sirenBurstTimer > 0f
                        if (sirenBurstTimer > 0f) sirenBurstTimer = (sirenBurstTimer - dt.toFloat()).coerceAtLeast(0f)
                        if (sirenOn && enEngine) {
                            val hi = ((globalTime * 2.4).toInt() % 2 == 0)
                            val sFreq = if (hi) 880.0 else 660.0
                            sirenPhase += twoPi * sFreq * dt
                            if (sirenPhase > twoPi) sirenPhase -= twoPi
                            mix += (sin(sirenPhase) + 0.22 * sin(sirenPhase * 3.0)) * 0.13
                        }

                        // 4. Crash metallic thud + low noise crunch
                        if (crashTimer > 0f) {
                            val env = (crashTimer / 0.34f).toDouble()
                            val n = (rng.nextDouble() * 2.0 - 1.0)
                            val thud = sin(twoPi * (72.0 * env + 28.0) * globalTime)
                            mix += (thud * 0.55 + n * 0.65) * env * 0.62
                            crashTimer = (crashTimer - dt.toFloat()).coerceAtLeast(0f)
                        }

                        // 5. Crisp gold coin chime
                        if (coinTimer > 0f) {
                            val freq = if (coinTimer > 0.08f) 1180.0 else 1568.0
                            chimePhase += twoPi * freq * dt
                            if (chimePhase > twoPi) chimePhase -= twoPi
                            mix += sin(chimePhase) * (coinTimer / 0.14f).coerceAtMost(1f) * 0.28
                            coinTimer = (coinTimer - dt.toFloat()).coerceAtLeast(0f)
                        }

                        // 6. Refuel ack tone
                        if (refuelTimer > 0f) {
                            val env = (refuelTimer / 0.35f).toDouble()
                            chimePhase += twoPi * 740.0 * dt
                            if (chimePhase > twoPi) chimePhase -= twoPi
                            mix += sin(chimePhase) * env * 0.22
                            refuelTimer = (refuelTimer - dt.toFloat()).coerceAtLeast(0f)
                        }
                    }

                    samples[i] = (mix.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
                }
                track.write(samples, 0, bufferSamples)
            }
        } catch (_: Exception) {
        } finally {
            try {
                track.stop()
                track.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopEngineAudio()
    }
}
