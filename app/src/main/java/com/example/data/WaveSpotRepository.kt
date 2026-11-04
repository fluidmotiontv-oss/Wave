package com.example.data

import com.example.model.BathymetryType
import com.example.model.SpotDifficulty
import com.example.model.TidePhase
import com.example.model.WaveSpot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WaveSpotRepository {
  private val initialSpots = listOf(
    WaveSpot(
      id = "pipeline",
      name = "Banzai Pipeline & Backdoor",
      location = "North Shore, Oahu",
      country = "Hawaii, USA",
      coordinates = "21.6649° N, 158.0539° W",
      latitude = 21.6649,
      longitude = -158.0539,
      difficulty = SpotDifficulty.EXPERT_SLAB,
      bathymetry = BathymetryType.SHALLOW_REEF_SLAB,
      defaultHeightMeters = 3.8f,
      maxHeightMeters = 7.5f,
      defaultPeriodSec = 15f,
      idealSwellDirectionDeg = 315f, // NW
      idealWindDirectionDeg = 135f,  // SE Trades (Offshore)
      bestSeason = "November – March",
      waterTempC = 25,
      tideRecommendation = TidePhase.MID_TIDE,
      hazards = listOf("Volcanic lava reef shelves", "Extreme hydraulic compression", "Crushing lip vortex", "Shallow depth under 1.5m"),
      description = "The gold standard of world class barrels. Deep ocean swells travel thousands of miles across the Pacific, abruptly striking an abrupt, shallow lava shelf.",
      hydrodynamicNotes = "Severe bathymetric transition creates instantaneous shoaling with an explosive plunging lip and hollow suction cavern.",
      isBookmarked = true
    ),
    WaveSpot(
      id = "teahupoo",
      name = "Teahupo'o (The End of the Road)",
      location = "Taiarapu-Ouest, Tahiti",
      country = "French Polynesia",
      coordinates = "17.8471° S, 149.2672° W",
      latitude = -17.8471,
      longitude = -149.2672,
      difficulty = SpotDifficulty.HEAVY_BIG_WAVE,
      bathymetry = BathymetryType.SHALLOW_REEF_SLAB,
      defaultHeightMeters = 4.2f,
      maxHeightMeters = 9.0f,
      defaultPeriodSec = 16f,
      idealSwellDirectionDeg = 210f, // SSW
      idealWindDirectionDeg = 45f,   // NE (Offshore)
      bestSeason = "April – October",
      waterTempC = 27,
      tideRecommendation = TidePhase.MID_TIDE,
      hazards = listOf("Dry reef below sea level", "Heavy hydraulic drawdown", "Extreme impact zone", "Remote lagoon pass"),
      description = "Not merely a wave, but an entire ocean folding over a semi-dry coral barrier. The wave face dips below the surrounding sea level due to extreme water evacuation.",
      hydrodynamicNotes = "Deep water ocean trench directly transitions to a 1.2m shallow coral shelf, generating the thickest lip-to-height ratio on Earth.",
      isBookmarked = true
    ),
    WaveSpot(
      id = "nazare",
      name = "Praia do Norte (Nazaré Canyon)",
      location = "Nazaré, Leiria",
      country = "Portugal",
      coordinates = "39.6053° N, 9.0853° W",
      latitude = 39.6053,
      longitude = -9.0853,
      difficulty = SpotDifficulty.HEAVY_BIG_WAVE,
      bathymetry = BathymetryType.DEEP_CANYON,
      defaultHeightMeters = 12.0f,
      maxHeightMeters = 26.0f,
      defaultPeriodSec = 18f,
      idealSwellDirectionDeg = 300f, // WNW
      idealWindDirectionDeg = 90f,   // East (Offshore)
      bestSeason = "October – March",
      waterTempC = 14,
      tideRecommendation = TidePhase.HIGH_TIDE,
      hazards = listOf("Megaswell volume 80ft+", "Vast multi-peak shifting pyramid", "Cold North Atlantic water", "Violent rip currents"),
      description = "Home to the largest ridden waves in human history. The colossal 5,000-meter deep submarine canyon funnels incoming North Atlantic energy into a triangular apex.",
      hydrodynamicNotes = "Constructive wave interference occurs when the deep canyon wave train converges with the shallow continental shelf wave train at the headland.",
      isBookmarked = false
    ),
    WaveSpot(
      id = "jbay",
      name = "Supertubes (Jeffreys Bay)",
      location = "Eastern Cape",
      country = "South Africa",
      coordinates = "34.0326° S, 24.9317° E",
      latitude = -34.0326,
      longitude = 24.9317,
      difficulty = SpotDifficulty.ADVANCED,
      bathymetry = BathymetryType.POINT_BREAK_LEDGE,
      defaultHeightMeters = 2.4f,
      maxHeightMeters = 4.5f,
      defaultPeriodSec = 14f,
      idealSwellDirectionDeg = 195f, // SSW
      idealWindDirectionDeg = 290f,  // WNW (Offshore)
      bestSeason = "May – September",
      waterTempC = 17,
      tideRecommendation = TidePhase.LOW_TIDE,
      hazards = listOf("Mussel-encrusted rocky ledge", "High speed freight-train sections", "Apex marine predators"),
      description = "Universally heralded as the most perfect right-hand point break on the planet. Peels mechanically for hundreds of meters through Boneyards, Supertubes, and Carpark.",
      hydrodynamicNotes = "Curvilinear bathymetric reef contour allows continuous, controlled peeling at critical speeds of 12-18 m/s without closing out.",
      isBookmarked = false
    ),
    WaveSpot(
      id = "mavericks",
      name = "Mavericks (Pillar Point)",
      location = "Half Moon Bay, California",
      country = "USA",
      coordinates = "37.4925° N, 122.5015° W",
      latitude = 37.4925,
      longitude = -122.5015,
      difficulty = SpotDifficulty.HEAVY_BIG_WAVE,
      bathymetry = BathymetryType.DEEP_CANYON,
      defaultHeightMeters = 7.5f,
      maxHeightMeters = 18.0f,
      defaultPeriodSec = 17f,
      idealSwellDirectionDeg = 310f, // NW
      idealWindDirectionDeg = 110f,  // ESE (Offshore)
      bestSeason = "November – March",
      waterTempC = 11,
      tideRecommendation = TidePhase.LOW_TIDE,
      hazards = listOf("Frigid Pacific water", "Underwater boulder caverns", "Violent hold-downs", "Heavy fog & isolation"),
      description = "A menacing cold-water behemoth forming 2 miles off the California coast. Giant swells wrap around a deep-water reef platform and pitch with frightening violence.",
      hydrodynamicNotes = "Subsea plateau convergence causes dramatic wave steepening, launching an enormous A-frame peak over deep reef trenches.",
      isBookmarked = false
    ),
    WaveSpot(
      id = "cloudbreak",
      name = "Cloudbreak (Kurukurumailani)",
      location = "Tavarua Barrier Reef",
      country = "Fiji",
      coordinates = "17.8767° S, 177.2003° E",
      latitude = -17.8767,
      longitude = 177.2003,
      difficulty = SpotDifficulty.EXPERT_SLAB,
      bathymetry = BathymetryType.SHALLOW_REEF_SLAB,
      defaultHeightMeters = 3.5f,
      maxHeightMeters = 7.0f,
      defaultPeriodSec = 16f,
      idealSwellDirectionDeg = 215f, // SW
      idealWindDirectionDeg = 115f,  // SE Trades (Offshore)
      bestSeason = "April – October",
      waterTempC = 26,
      tideRecommendation = TidePhase.RISING_TIDE,
      hazards = listOf("Live fire coral reef", "Fast multi-bowl freight train", "Strong offshore trade winds"),
      description = "A legendary barrier reef left-hander located 3 miles out in open ocean. As the swell grows, it transforms from playful racing walls into colossal cavernous barrels.",
      hydrodynamicNotes = "Stepped coral ledge induces secondary and tertiary shoaling stages, creating multi-chamber barrels that accelerate down the reef line.",
      isBookmarked = false
    ),
    WaveSpot(
      id = "uluwatu",
      name = "Uluwatu (The Peak & Racetrack)",
      location = "Bukit Peninsula, Bali",
      country = "Indonesia",
      coordinates = "8.8291° S, 115.0844° E",
      latitude = -8.8291,
      longitude = 115.0844,
      difficulty = SpotDifficulty.ADVANCED,
      bathymetry = BathymetryType.SHALLOW_REEF_SLAB,
      defaultHeightMeters = 2.2f,
      maxHeightMeters = 5.0f,
      defaultPeriodSec = 15f,
      idealSwellDirectionDeg = 210f, // SSW
      idealWindDirectionDeg = 110f,  // ESE Trades (Offshore)
      bestSeason = "April – October",
      waterTempC = 28,
      tideRecommendation = TidePhase.LOW_TIDE,
      hazards = listOf("Sharp limestone reef", "Submerged tidal cave exit", "Strong Indian Ocean currents"),
      description = "The spiritual epicenter of Indonesian surfing, perched beneath ancient cliff temples. Offers multiple legendary sections: Temples, The Peak, Outside Corner, and The Racetrack.",
      hydrodynamicNotes = "Limestone reef amphitheater refracts Indian Ocean roaring-forties swells into consistent peeling lefts across multiple tidal tiers.",
      isBookmarked = false
    ),
    WaveSpot(
      id = "superbank",
      name = "Gold Coast Superbank (Snapper Rocks)",
      location = "Coolangatta, Queensland",
      country = "Australia",
      coordinates = "28.1633° S, 153.5489° E",
      latitude = -28.1633,
      longitude = 153.5489,
      difficulty = SpotDifficulty.INTERMEDIATE,
      bathymetry = BathymetryType.SANDBAR_BEACH,
      defaultHeightMeters = 1.8f,
      maxHeightMeters = 3.5f,
      defaultPeriodSec = 12f,
      idealSwellDirectionDeg = 115f, // ESE
      idealWindDirectionDeg = 240f,  // SW (Offshore)
      bestSeason = "January – June",
      waterTempC = 24,
      tideRecommendation = TidePhase.LOW_TIDE,
      hazards = listOf("Extreme crowd density", "Heavy sweep currents", "Shallow sandbars"),
      description = "One of the longest and most machine-like wave corridors on Earth. Connects Snapper Rocks, Rainbow Bay, Greenmount, and Kirra into single rides exceeding 1.5 kilometers.",
      hydrodynamicNotes = "Pumping sand sediment drift creates a continuous uniform bathymetric contour, allowing continuous peel angles of 45-55 degrees.",
      isBookmarked = false
    )
  )

  private val _spots = MutableStateFlow(initialSpots)
  val spots: StateFlow<List<WaveSpot>> = _spots.asStateFlow()

  fun toggleBookmark(spotId: String) {
    _spots.value = _spots.value.map { spot ->
      if (spot.id == spotId) {
        spot.copy(isBookmarked = !spot.isBookmarked)
      } else {
        spot
      }
    }
  }

  fun getSpotById(spotId: String): WaveSpot? {
    return _spots.value.find { it.id == spotId }
  }
}
