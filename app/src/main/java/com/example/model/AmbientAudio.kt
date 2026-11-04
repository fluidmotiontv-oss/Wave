package com.example.model

enum class SoundscapeMode(
  val callsign: String,
  val frequencyChannel: String,
  val title: String,
  val subtitle: String,
  val baseFreqHz: Float,
  val swellCycleSeconds: Float,
  val rumbleIntensity: Float,
  val foamHissIntensity: Float
) {
  DEEP_OCEAN_DRONE(
    "WWDWS",
    "104.2 FM",
    "Deep Ocean Drone",
    "432Hz Sub-Harmonic Oceanic Drone",
    432f,
    14f,
    0.85f,
    0.2f
  ),
  MIDNIGHT_TIDE(
    "WWDWS",
    "98.5 FM",
    "Midnight Pacific Tide",
    "Gentle rhythmic shorebreak washing over sand",
    216f,
    11f,
    0.5f,
    0.65f
  ),
  BARREL_RESONANCE(
    "WWDWS",
    "92.1 FM",
    "Barrel Vortex Acoustic",
    "Sub-bass cavern acoustic vortex resonance",
    128f,
    9f,
    0.95f,
    0.45f
  ),
  BIOLUMINESCENT_CHILL(
    "WWDWS",
    "107.9 FM",
    "Bioluminescent Calm",
    "Ethereal shimmering oceanic harmonic tones",
    528f,
    16f,
    0.35f,
    0.35f
  ),
  STORM_SURGE_LOFI(
    "WWDWS",
    "88.3 FM",
    "Storm Surge Lofi",
    "Distant oceanic swell rumble and rain texture",
    160f,
    7f,
    0.9f,
    0.8f
  );

  val fullBroadcastTitle: String
    get() = "$callsign $frequencyChannel • $title"
}

data class RadioPlayerState(
  val isPlaying: Boolean = false,
  val currentSoundscape: SoundscapeMode = SoundscapeMode.DEEP_OCEAN_DRONE,
  val volume: Float = 0.75f,
  val sleepTimerRemainingSec: Int? = null,
  val isBackgroundActive: Boolean = true
)
