package com.example.model

enum class SpotDifficulty(val label: String, val level: Int) {
  BEGINNER("Beginner", 1),
  INTERMEDIATE("Intermediate", 2),
  ADVANCED("Advanced", 3),
  EXPERT_SLAB("Expert Slab", 4),
  HEAVY_BIG_WAVE("Extreme Big Wave", 5)
}

data class WaveSpot(
  val id: String,
  val name: String,
  val location: String,
  val country: String,
  val coordinates: String,
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val difficulty: SpotDifficulty,
  val bathymetry: BathymetryType,
  val defaultHeightMeters: Float,
  val maxHeightMeters: Float,
  val defaultPeriodSec: Float,
  val idealSwellDirectionDeg: Float,
  val idealWindDirectionDeg: Float,
  val bestSeason: String,
  val waterTempC: Int,
  val tideRecommendation: TidePhase,
  val hazards: List<String>,
  val description: String,
  val hydrodynamicNotes: String,
  val isBookmarked: Boolean = false
) {
  // Returns a condition score (0 to 100%) calculated against live simulation parameters
  fun calculateConditionMatch(params: SimulationParams): Int {
    val swellDiff = kotlin.math.abs((idealSwellDirectionDeg - params.swellDirectionDeg + 360f) % 360f)
    val swellScore = (1f - (swellDiff / 180f)).coerceIn(0f, 1f) * 40f

    val isOffshore = WavePhysics.isOffshoreWind(params.swellDirectionDeg, params.windDirectionDeg)
    val windScore = if (isOffshore) 35f else 10f

    val heightScore = ((params.waveHeightMeters / defaultHeightMeters).coerceIn(0.2f, 1.8f) / 1.8f) * 25f

    return (swellScore + windScore + heightScore).toInt().coerceIn(20, 99)
  }
}
