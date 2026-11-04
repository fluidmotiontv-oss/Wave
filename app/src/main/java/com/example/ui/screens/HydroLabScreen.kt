package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BathymetryType
import com.example.model.BreakerType
import com.example.model.WavePhysics
import com.example.ui.components.BreakerDiagram
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold
import java.util.Locale

@Composable
fun HydroLabScreen() {
  var selectedTab by remember { mutableIntStateOf(0) }

  // Interactive Calculator State
  var waveHeight by remember { mutableFloatStateOf(3.5f) }
  var wavePeriod by remember { mutableFloatStateOf(15.0f) }
  var selectedBathymetry by remember { mutableStateOf<BathymetryType>(BathymetryType.SHALLOW_REEF_SLAB) }

  // Live Calculations
  val celerityMS = WavePhysics.calculateDeepWaterCelerity(wavePeriod)
  val celerityKMH = celerityMS * 3.6f
  val celerityKnots = celerityMS * 1.94384f
  val wavelengthM = WavePhysics.calculateDeepWaterWavelength(wavePeriod)
  val energyFluxKW = WavePhysics.calculateWaveEnergyFluxKW(waveHeight, wavePeriod)
  val energyFluxMW = energyFluxKW / 1000f
  val breakingDepthM = WavePhysics.calculateBreakingDepth(waveHeight, selectedBathymetry)
  val iribarren = WavePhysics.calculateIribarrenNumber(waveHeight, wavePeriod, selectedBathymetry)
  val breakerType = WavePhysics.classifyBreaker(iribarren)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OceanDeep)
      .padding(horizontal = 16.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "HYDRODYNAMIC LAB",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          letterSpacing = 1.sp
        )
        Text(
          text = "Quantitative oceanic fluid mechanics & breaking physics",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.Default.Science,
        contentDescription = null,
        tint = CyanNeon,
        modifier = Modifier.size(24.dp)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Calculator Tabs
    val tabs = listOf("Breaker Classifier", "Wave Celerity", "Energy Flux", "Breaking Depth")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(tabs.indices.toList()) { index ->
        val isSelected = selectedTab == index
        Box(
          modifier = Modifier
            .testTag("lab_tab_$index")
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else OceanCard)
            .border(1.dp, if (isSelected) CyanNeon else OceanCardBorder, RoundedCornerShape(10.dp))
            .clickable { selectedTab = index }
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          Text(
            text = tabs[index],
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Input Parameter Controls Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = OceanCard),
      shape = RoundedCornerShape(16.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, OceanCardBorder)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "VARIABLE FLUID PARAMETERS",
          style = MaterialTheme.typography.labelSmall,
          color = SovereignGold,
          letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Wave Height Slider
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Wave Height (H)", style = MaterialTheme.typography.labelMedium, color = Color.White)
          Text(String.format(Locale.US, "%.1f m", waveHeight), style = MaterialTheme.typography.labelMedium, color = CyanNeon)
        }
        Slider(
          value = waveHeight,
          onValueChange = { waveHeight = it },
          valueRange = 0.5f..20.0f,
          colors = SliderDefaults.colors(thumbColor = CyanNeon, activeTrackColor = CyanNeon)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Period Slider
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Wave Period (T)", style = MaterialTheme.typography.labelMedium, color = Color.White)
          Text(String.format(Locale.US, "%.0f s", wavePeriod), style = MaterialTheme.typography.labelMedium, color = CyanNeon)
        }
        Slider(
          value = wavePeriod,
          onValueChange = { wavePeriod = it },
          valueRange = 5f..22f,
          colors = SliderDefaults.colors(thumbColor = CyanNeon, activeTrackColor = CyanNeon)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Bathymetry Profile
        Text("Bathymetric Seabed Profile", style = MaterialTheme.typography.labelMedium, color = Color.White)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(BathymetryType.entries) { bathy ->
            val isSelected = selectedBathymetry == bathy
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) OceanSurface else OceanMidnight)
                .border(1.dp, if (isSelected) CyanNeon else OceanCardBorder, RoundedCornerShape(8.dp))
                .clickable { selectedBathymetry = bathy }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                text = "${bathy.label} (${bathy.slopeAngleDeg}°)",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Calculator Output Cards depending on selectedTab
    when (selectedTab) {
      0 -> {
        // Breaker Classifier Tab
        Text(
          text = "IRIBARREN SURF SIMILARITY CLASSIFICATION",
          style = MaterialTheme.typography.labelSmall,
          color = CyanNeon
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Live calculation result box
        CalculationResultCard(
          title = "Iribarren Number (ξ)",
          formula = "ξ = tan(β) / √(H / L₀)",
          result = String.format(Locale.US, "%.2f", iribarren),
          unit = breakerType.label,
          description = "Dimensionless parameter dictating whether energy tumbles as gentle spilling, pitches as a hollow plunging barrel, or surges."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Live Breaker Type Diagram
        BreakerDiagram(type = breakerType)
      }

      1 -> {
        // Wave Celerity (Speed) Tab
        Text(
          text = "DEEP WATER PHASE SPEED (CELERITY)",
          style = MaterialTheme.typography.labelSmall,
          color = CyanNeon
        )
        Spacer(modifier = Modifier.height(8.dp))

        CalculationResultCard(
          title = "Propagation Velocity (C)",
          formula = "C = (g · T) / (2π)",
          result = String.format(Locale.US, "%.1f", celerityMS),
          unit = "m/s",
          description = "Deep water wave velocity is strictly governed by period. In open ocean, longer period wave trains outrun shorter period chop."
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(OceanCard)
              .border(1.dp, OceanCardBorder, RoundedCornerShape(12.dp))
              .padding(14.dp)
          ) {
            Column {
              Text("Speed in km/h", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(String.format(Locale.US, "%.1f km/h", celerityKMH), style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .background(OceanCard)
              .border(1.dp, OceanCardBorder, RoundedCornerShape(12.dp))
              .padding(14.dp)
          ) {
            Column {
              Text("Deep Wavelength (L₀)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(String.format(Locale.US, "%.0f meters", wavelengthM), style = MaterialTheme.typography.titleMedium, color = SovereignGold)
            }
          }
        }
      }

      2 -> {
        // Energy Flux Tab
        Text(
          text = "WAVE ENERGY FLUX & HYDRAULIC POWER",
          style = MaterialTheme.typography.labelSmall,
          color = CyanNeon
        )
        Spacer(modifier = Modifier.height(8.dp))

        CalculationResultCard(
          title = "Wave Power Density (P)",
          formula = "P = (ρ · g² · H² · T) / (32π)",
          result = String.format(Locale.US, "%.1f", energyFluxKW),
          unit = "kW/m",
          description = "Power carried per linear meter of wave crest. Notice that energy scales with the square of wave height: doubling height quadruples energy!"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OceanCard)
            .border(1.dp, SovereignGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(16.dp)
        ) {
          Column {
            Text("Equivalent Power in Megawatts", style = MaterialTheme.typography.labelSmall, color = SovereignGold)
            Text(
              text = String.format(Locale.US, "%.2f MW per 100 meters of crest", energyFluxMW * 100f),
              style = MaterialTheme.typography.titleMedium,
              color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Enough instantaneous kinetic energy to power thousands of residential homes.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      3 -> {
        // Breaking Depth Tab
        Text(
          text = "CRITICAL SHOALING DEPTH LIMIT",
          style = MaterialTheme.typography.labelSmall,
          color = CyanNeon
        )
        Spacer(modifier = Modifier.height(8.dp))

        CalculationResultCard(
          title = "Breaking Water Depth (d_b)",
          formula = "d_b = H_b / γ",
          result = String.format(Locale.US, "%.1f", breakingDepthM),
          unit = "meters",
          description = "The ocean depth at which the orbital water particles become unstable, causing the wave crest to launch forward into a breaker."
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OceanCard)
            .border(1.dp, OceanCardBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
        ) {
          Column {
            Text("Breaker Index (γ) for ${selectedBathymetry.label}", style = MaterialTheme.typography.labelSmall, color = CyanNeon)
            Text(
              text = when (selectedBathymetry) {
                BathymetryType.SHALLOW_REEF_SLAB -> "γ = 1.05 (Very hollow plunging reef)"
                BathymetryType.DEEP_CANYON -> "γ = 1.15 (Extreme canyon focusing)"
                BathymetryType.POINT_BREAK_LEDGE -> "γ = 0.88 (Refracting curved ledge)"
                BathymetryType.SANDBAR_BEACH -> "γ = 0.78 (Standard McCowan limit)"
                else -> "γ = 0.88"
              },
              style = MaterialTheme.typography.titleSmall,
              color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Steeper seabed slopes allow waves to penetrate into shallower water before breaking, yielding significantly more violent, hollow plunging lips.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(90.dp))
  }
}

@Composable
private fun CalculationResultCard(
  title: String,
  formula: String,
  result: String,
  unit: String,
  description: String
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(OceanMidnight)
      .border(1.dp, CyanNeon.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
      .padding(16.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(text = title, style = MaterialTheme.typography.labelMedium, color = SovereignGold)
          Text(text = formula, style = MaterialTheme.typography.bodySmall, color = CyanNeon, letterSpacing = 0.5.sp)
        }
        Row(verticalAlignment = Alignment.Bottom) {
          Text(text = result, style = MaterialTheme.typography.displayMedium, color = Color.White)
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = unit, style = MaterialTheme.typography.titleMedium, color = CyanNeon, modifier = Modifier.padding(bottom = 4.dp))
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}
