package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BreakerType
import com.example.model.LightingPreset
import com.example.model.SimulationParams
import com.example.model.WavePhysics
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.SovereignGold
import java.util.Locale

@Composable
fun WaveScienceHUD(
  params: SimulationParams,
  onLightingChange: (LightingPreset) -> Unit,
  modifier: Modifier = Modifier
) {
  var showDetails by remember { mutableStateOf(false) }

  // Scientific calculations
  val celerity = WavePhysics.calculateDeepWaterCelerity(params.periodSeconds)
  val energyFluxKW = WavePhysics.calculateWaveEnergyFluxKW(params.waveHeightMeters, params.periodSeconds)
  val breakingDepth = WavePhysics.calculateBreakingDepth(params.waveHeightMeters, params.bathymetry)
  val iribarren = WavePhysics.calculateIribarrenNumber(params.waveHeightMeters, params.periodSeconds, params.bathymetry)
  val breakerType = WavePhysics.classifyBreaker(iribarren)
  val barrelOpenness = (WavePhysics.calculateBarrelOpenness(params) * 100f).toInt()
  val isOffshore = WavePhysics.isOffshoreWind(params.swellDirectionDeg, params.windDirectionDeg)
  val peelSpeed = WavePhysics.calculatePeelSpeed(params.waveHeightMeters, params.periodSeconds, params.bathymetry)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    // Top HUD Row: Floating quick badges
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Primary Breaker Badge
      Box(
        modifier = Modifier
          .testTag("breaker_badge")
          .clip(RoundedCornerShape(12.dp))
          .background(OceanCard.copy(alpha = 0.88f))
          .border(1.dp, CyanNeon.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
          .clickable { showDetails = !showDetails }
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Waves,
            contentDescription = "Breaker Type",
            tint = CyanNeon,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = breakerType.label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
          )
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Details",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      // Energy Power Badge
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .background(OceanCard.copy(alpha = 0.88f))
          .border(1.dp, SovereignGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = "Energy",
            tint = SovereignGold,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = String.format(Locale.US, "%.1f kW/m", energyFluxKW),
            style = MaterialTheme.typography.labelMedium,
            color = SovereignGold
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Expandable Detailed Physics Breakdown
    AnimatedVisibility(
      visible = showDetails,
      enter = fadeIn(),
      exit = fadeOut()
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(OceanMidnight.copy(alpha = 0.94f))
          .border(1.dp, OceanCardBorder, RoundedCornerShape(16.dp))
          .padding(14.dp)
      ) {
        Column {
          Text(
            text = "HYDRODYNAMIC WAVE METRICS",
            style = MaterialTheme.typography.labelMedium,
            color = CyanNeon,
            letterSpacing = 1.sp
          )
          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            MetricItem(
              icon = Icons.Default.Speed,
              title = "Celerity (Speed)",
              value = String.format(Locale.US, "%.1f m/s", celerity),
              sub = String.format(Locale.US, "Peel: %.1f m/s", peelSpeed)
            )
            MetricItem(
              icon = Icons.Default.Water,
              title = "Breaking Depth",
              value = String.format(Locale.US, "%.1f m", breakingDepth),
              sub = params.bathymetry.label
            )
            MetricItem(
              icon = Icons.Default.Air,
              title = "Barrel Ratio",
              value = "$barrelOpenness%",
              sub = if (isOffshore) "Offshore Groomed" else "Cross/Onshore"
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "${breakerType.description} Iribarren similarity parameter: ${String.format(Locale.US, "%.2f", iribarren)} (${breakerType.iribarrenRange}).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Quick Lighting Preset Selector Row
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      items(LightingPreset.entries) { preset ->
        val isSelected = params.lighting == preset
        Box(
          modifier = Modifier
            .testTag("lighting_${preset.name}")
            .clip(RoundedCornerShape(10.dp))
            .background(
              if (isSelected) CyanNeon.copy(alpha = 0.22f) else OceanCard.copy(alpha = 0.7f)
            )
            .border(
              width = 1.dp,
              color = if (isSelected) CyanNeon else Color.Transparent,
              shape = RoundedCornerShape(10.dp)
            )
            .clickable { onLightingChange(preset) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.LightMode,
              contentDescription = null,
              tint = if (isSelected) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = preset.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetricItem(
  icon: ImageVector,
  title: String,
  value: String,
  sub: String
) {
  Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = CyanNeon,
        modifier = Modifier.size(13.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = Color.White
    )
    Text(
      text = sub,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 10.sp
    )
  }
}
