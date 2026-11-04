package com.example.model

import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.tan

enum class BathymetryType(val label: String, val slopeAngleDeg: Float, val description: String) {
  SHALLOW_REEF_SLAB("Shallow Reef Slab", 12f, "Abrupt volcanic shelf causing extreme hydraulic drawdown and hollow plunging barrels."),
  SANDBAR_BEACH("Sandbar / Beach", 3.5f, "Gradual sloping sandbar producing forgiving spilling and peeling peaks."),
  DEEP_CANYON("Deep Submarine Canyon", 18f, "Bathymetric funneling refraction concentrating colossal energy peaks (e.g. Nazaré)."),
  POINT_BREAK_LEDGE("Point Break Ledge", 6f, "Consistent curved bathymetric contour generating mechanical peeling point waves.")
}

enum class BreakerType(val label: String, val description: String, val iribarrenRange: String) {
  SPILLING("Spilling Breaker", "Gently sloping seabed; crest tumbles softly down the front face. Forgiving & fun.", "ξ < 0.5"),
  PLUNGING("Plunging / Barrel", "Steep bottom transition; wave crest curls forward over a hollow air vortex.", "0.5 ≤ ξ < 3.3"),
  COLLAPSING("Collapsing Breaker", "Extreme steepness where the face collapses directly without a defined curl.", "3.3 ≤ ξ < 4.0"),
  SURGING("Surging Breaker", "Very steep seabed; wave surges directly up the reef/shore without breaking.", "ξ ≥ 4.0")
}

enum class TidePhase(val label: String) {
  LOW_TIDE("Low Tide"),
  RISING_TIDE("Rising Tide"),
  MID_TIDE("Mid Tide"),
  HIGH_TIDE("High Tide"),
  FALLING_TIDE("Falling Tide")
}

enum class LightingPreset(val label: String, val ambientFactor: Float, val glowIntensity: Float) {
  BIOLUMINESCENT_NIGHT("Bioluminescent Abyss", 0.3f, 1.0f),
  SUNSET_AMBER("Sunset Amber", 0.65f, 0.7f),
  NOON_CYAN("High Noon Cobalt", 0.9f, 0.5f),
  STORM_SURGE("Storm Surge Neon", 0.4f, 0.85f),
  DEEP_TRENCH("Deep Ocean Trench", 0.2f, 0.9f)
}

data class SimulationParams(
  val waveHeightMeters: Float = 3.2f,      // 0.5m to 25m
  val periodSeconds: Float = 14f,          // 5s to 24s
  val swellDirectionDeg: Float = 315f,     // NW
  val windSpeedKnots: Float = 8f,          // 0 to 45 knots
  val windDirectionDeg: Float = 135f,      // SE (Offshore)
  val bathymetry: BathymetryType = BathymetryType.SHALLOW_REEF_SLAB,
  val tide: TidePhase = TidePhase.MID_TIDE,
  val lighting: LightingPreset = LightingPreset.BIOLUMINESCENT_NIGHT
)

object WavePhysics {
  const val GRAVITY = 9.81f // m/s^2
  const val SEAWATER_DENSITY = 1025f // kg/m^3

  // Deep water wave celerity: C = (g * T) / (2 * pi)
  fun calculateDeepWaterCelerity(period: Float): Float {
    return (GRAVITY * period) / (2f * PI.toFloat())
  }

  // Deep water wavelength: L0 = C * T = (g * T^2) / (2 * pi)
  fun calculateDeepWaterWavelength(period: Float): Float {
    return (GRAVITY * period * period) / (2f * PI.toFloat())
  }

  // Breaking Depth: db = Hb / gamma (gamma typically 0.78 for flat, up to 1.1 for steep reef)
  fun calculateBreakingDepth(waveHeight: Float, bathymetry: BathymetryType): Float {
    val breakerIndexGamma = when (bathymetry) {
      BathymetryType.SHALLOW_REEF_SLAB -> 1.05f
      BathymetryType.DEEP_CANYON -> 1.15f
      BathymetryType.POINT_BREAK_LEDGE -> 0.88f
      BathymetryType.SANDBAR_BEACH -> 0.78f
    }
    return waveHeight / breakerIndexGamma
  }

  // Wave Energy Flux / Power: P = (rho * g^2 * H^2 * T) / (32 * pi) in kW/m
  fun calculateWaveEnergyFluxKW(waveHeight: Float, period: Float): Float {
    val powerWatts = (SEAWATER_DENSITY * (GRAVITY * GRAVITY) * (waveHeight * waveHeight) * period) / (32f * PI.toFloat())
    return powerWatts / 1000f
  }

  // Iribarren number: xi = tan(beta) / sqrt(Hb / L0)
  fun calculateIribarrenNumber(waveHeight: Float, period: Float, bathymetry: BathymetryType): Float {
    val slopeRad = (bathymetry.slopeAngleDeg * (PI / 180f)).toFloat()
    val tanBeta = tan(slopeRad)
    val l0 = calculateDeepWaterWavelength(period)
    val steepness = (waveHeight / l0).coerceAtLeast(0.0001f)
    return tanBeta / sqrt(steepness)
  }

  // Breaker type classification based on Iribarren number
  fun classifyBreaker(iribarren: Float): BreakerType {
    return when {
      iribarren < 0.5f -> BreakerType.SPILLING
      iribarren < 3.3f -> BreakerType.PLUNGING
      iribarren < 4.0f -> BreakerType.COLLAPSING
      else -> BreakerType.SURGING
    }
  }

  // Relative Wind Effect: checks if wind is offshore (blowing into wave face) vs onshore
  fun isOffshoreWind(swellDirDeg: Float, windDirDeg: Float): Boolean {
    // Wave approaches from swellDir, moves towards (swellDir + 180)
    // Offshore wind blows from land toward sea, holding wave face up
    val diff = kotlin.math.abs((swellDirDeg - windDirDeg + 360f) % 360f)
    return diff in 135f..225f
  }

  // Peel speed rating (m/s)
  fun calculatePeelSpeed(waveHeight: Float, period: Float, bathymetry: BathymetryType): Float {
    val celerity = calculateDeepWaterCelerity(period) * 0.75f // shallow water adjustment
    val angleRad = when (bathymetry) {
      BathymetryType.POINT_BREAK_LEDGE -> 45f * (PI.toFloat() / 180f)
      BathymetryType.SHALLOW_REEF_SLAB -> 30f * (PI.toFloat() / 180f)
      BathymetryType.DEEP_CANYON -> 20f * (PI.toFloat() / 180f)
      BathymetryType.SANDBAR_BEACH -> 50f * (PI.toFloat() / 180f)
    }
    return (celerity / kotlin.math.sin(angleRad)).coerceIn(5f, 35f)
  }

  // Barrel Hollow Ratio (0% flat face to 100% round spitting cylinder)
  fun calculateBarrelOpenness(params: SimulationParams): Float {
    val base = when (params.bathymetry) {
      BathymetryType.SHALLOW_REEF_SLAB -> 0.85f
      BathymetryType.DEEP_CANYON -> 0.75f
      BathymetryType.POINT_BREAK_LEDGE -> 0.65f
      BathymetryType.SANDBAR_BEACH -> 0.40f
    }
    val offshoreBonus = if (isOffshoreWind(params.swellDirectionDeg, params.windDirectionDeg)) 0.15f else -0.2f
    val periodBonus = ((params.periodSeconds - 10f) / 14f) * 0.15f
    return (base + offshoreBonus + periodBonus).coerceIn(0.1f, 0.99f)
  }
}
