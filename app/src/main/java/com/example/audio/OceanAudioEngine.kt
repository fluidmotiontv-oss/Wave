package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.SoundscapeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.PI
import kotlin.math.sin

class OceanAudioEngine {
  private val sampleRate = 44100
  private var audioTrack: AudioTrack? = null
  private var audioJob: Job? = null
  private val scope = CoroutineScope(Dispatchers.Default)

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _currentMode = MutableStateFlow(SoundscapeMode.DEEP_OCEAN_DRONE)
  val currentMode: StateFlow<SoundscapeMode> = _currentMode.asStateFlow()

  private val _volume = MutableStateFlow(0.75f)
  val volume: StateFlow<Float> = _volume.asStateFlow()

  // Real-time audio waveform visualizer values (16 frequency bars normalized 0f..1f)
  private val _visualizerBars = MutableStateFlow(List(16) { 0.1f })
  val visualizerBars: StateFlow<List<Float>> = _visualizerBars.asStateFlow()

  fun setMode(mode: SoundscapeMode) {
    _currentMode.value = mode
    if (_isPlaying.value) {
      stop()
      start()
    }
  }

  fun setVolume(vol: Float) {
    val clamped = vol.coerceIn(0f, 1f)
    _volume.value = clamped
    audioTrack?.setVolume(clamped)
  }

  fun togglePlay() {
    if (_isPlaying.value) {
      stop()
    } else {
      start()
    }
  }

  fun start() {
    if (_isPlaying.value) return
    _isPlaying.value = true

    val bufferSize = AudioTrack.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_OUT_MONO,
      AudioFormat.ENCODING_PCM_16BIT
    ) * 2

    audioTrack = AudioTrack.Builder()
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build()
      )
      .setAudioFormat(
        AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setSampleRate(sampleRate)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .build()
      )
      .setBufferSizeInBytes(bufferSize)
      .setTransferMode(AudioTrack.MODE_STREAM)
      .build()

    audioTrack?.setVolume(_volume.value)
    audioTrack?.play()

    audioJob = scope.launch {
      val random = Random()
      var b0 = 0f
      var b1 = 0f
      var b2 = 0f
      var phaseTone = 0.0
      var phaseSwell = 0.0

      val chunkSize = 1024
      val audioBuffer = ShortArray(chunkSize)

      while (isActive && _isPlaying.value) {
        val mode = _currentMode.value
        val swellPeriod = mode.swellCycleSeconds
        val swellFreq = 1.0 / swellPeriod
        val baseToneFreq = mode.baseFreqHz.toDouble()

        for (i in 0 until chunkSize) {
          // LFO for swell swell (rolling in and out like ocean sets)
          val swellMod = ((sin(2.0 * PI * phaseSwell) + 1.0) / 2.0).toFloat()
          phaseSwell += swellFreq / sampleRate
          if (phaseSwell >= 1.0) phaseSwell -= 1.0

          // Pink/Brown noise filter (simulating deep ocean wash & foam)
          val white = (random.nextFloat() * 2f - 1f)
          b0 = 0.99f * b0 + white * 0.05f
          b1 = 0.96f * b1 + white * 0.11f
          b2 = 0.86f * b2 + white * 0.25f
          val pinkNoise = (b0 + b1 + b2) * 0.35f

          // Low-pass filtered rumble (waves breaking)
          val rumble = pinkNoise * (0.3f + 0.7f * swellMod) * mode.rumbleIntensity

          // High-frequency wash hiss (foam receding on reef/shore)
          val foamHiss = white * 0.08f * (1f - swellMod * 0.6f) * mode.foamHissIntensity

          // Pure sub-harmonic oceanic tone
          val tone = (sin(2.0 * PI * phaseTone) * 0.15 * (0.7 + 0.3 * swellMod)).toFloat()
          phaseTone += baseToneFreq / sampleRate
          if (phaseTone >= 1.0) phaseTone -= 1.0

          val mixed = (rumble + foamHiss + tone).coerceIn(-1f, 1f)
          audioBuffer[i] = (mixed * 32767).toInt().toShort()
        }

        audioTrack?.write(audioBuffer, 0, chunkSize)

        // Update animated visualizer spectrum
        val currentSwell = ((sin(2.0 * PI * phaseSwell) + 1.0) / 2.0).toFloat()
        val bars = List(16) { barIndex ->
          val barPhase = (barIndex.toFloat() / 16f) * PI.toFloat()
          val height = 0.15f + 0.75f * (currentSwell * sin(barPhase).coerceAtLeast(0f) + random.nextFloat() * 0.1f)
          height.coerceIn(0.08f, 1f)
        }
        _visualizerBars.value = bars
      }
    }
  }

  fun stop() {
    _isPlaying.value = false
    audioJob?.cancel()
    audioJob = null
    try {
      audioTrack?.stop()
      audioTrack?.release()
    } catch (_: Exception) {}
    audioTrack = null
    _visualizerBars.value = List(16) { 0.1f }
  }

  fun release() {
    stop()
  }
}
