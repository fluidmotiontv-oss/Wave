package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BathymetryType
import com.example.model.SimulationParams
import com.example.model.TidePhase
import com.example.model.WavePhysics
import com.example.model.WaveSpot
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.SovereignGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaveControlsSheet(
  params: SimulationParams,
  spots: List<WaveSpot>,
  onParamsChange: (SimulationParams) -> Unit,
  onLoadSpot: (WaveSpot) -> Unit,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = OceanMidnight,
    dragHandle = null
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 16.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "HYDRODYNAMIC CONTROLS",
            style = MaterialTheme.typography.titleLarge,
            color = CyanNeon,
            letterSpacing = 1.sp
          )
          Text(
            text = "Manipulate real-time fluid & bathymetric parameters",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_controls_sheet")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color.White
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Quick Spot Loader
      Text(
        text = "LOAD WORLD-CLASS SPOT PHYSICS",
        style = MaterialTheme.typography.labelSmall,
        color = SovereignGold,
        letterSpacing = 0.5.sp
      )
      Spacer(modifier = Modifier.height(8.dp))
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(spots) { spot ->
          Box(
            modifier = Modifier
              .testTag("load_spot_${spot.id}")
              .clip(RoundedCornerShape(10.dp))
              .background(OceanCard)
              .border(1.dp, OceanCardBorder, RoundedCornerShape(10.dp))
              .clickable { onLoadSpot(spot) }
              .padding(horizontal = 12.dp, vertical = 7.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = null,
                tint = CyanNeon,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = spot.name.split(" ").first(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Wave Height Slider
      ControlSlider(
        title = "Swell Height",
        valueLabel = String.format(Locale.US, "%.1f m (%.1f ft)", params.waveHeightMeters, params.waveHeightMeters * 3.28084f),
        value = params.waveHeightMeters,
        range = 0.8f..18.0f,
        onValueChange = { onParamsChange(params.copy(waveHeightMeters = it)) }
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Swell Period Slider
      ControlSlider(
        title = "Swell Period",
        valueLabel = String.format(Locale.US, "%.0f seconds", params.periodSeconds),
        value = params.periodSeconds,
        range = 6f..22f,
        onValueChange = { onParamsChange(params.copy(periodSeconds = it)) }
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Wind Speed Slider
      val isOffshore = WavePhysics.isOffshoreWind(params.swellDirectionDeg, params.windDirectionDeg)
      ControlSlider(
        title = "Wind Velocity",
        valueLabel = String.format(Locale.US, "%.0f kts (%s)", params.windSpeedKnots, if (isOffshore) "Offshore" else "Onshore/Cross"),
        value = params.windSpeedKnots,
        range = 0f..40f,
        onValueChange = { onParamsChange(params.copy(windSpeedKnots = it)) }
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Bathymetry Selector
      Text(
        text = "BATHYMETRY PROFILE",
        style = MaterialTheme.typography.labelSmall,
        color = CyanNeon
      )
      Spacer(modifier = Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BathymetryType.entries.forEach { bathy ->
          val selected = params.bathymetry == bathy
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("bathy_${bathy.name}")
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) CyanNeon.copy(alpha = 0.15f) else OceanCard)
              .border(1.dp, if (selected) CyanNeon else OceanCardBorder, RoundedCornerShape(10.dp))
              .clickable { onParamsChange(params.copy(bathymetry = bathy)) }
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Landscape,
              contentDescription = null,
              tint = if (selected) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "${bathy.label} (${bathy.slopeAngleDeg}° slope)",
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = bathy.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Tide Phase Selector
      Text(
        text = "TIDAL STAGE",
        style = MaterialTheme.typography.labelSmall,
        color = CyanNeon
      )
      Spacer(modifier = Modifier.height(8.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TidePhase.entries) { tide ->
          val selected = params.tide == tide
          Box(
            modifier = Modifier
              .testTag("tide_${tide.name}")
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) SovereignGold.copy(alpha = 0.2f) else OceanCard)
              .border(1.dp, if (selected) SovereignGold else OceanCardBorder, RoundedCornerShape(10.dp))
              .clickable { onParamsChange(params.copy(tide = tide)) }
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Text(
              text = tide.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Reset Defaults Button
      Button(
        onClick = { onParamsChange(SimulationParams()) },
        colors = ButtonDefaults.buttonColors(containerColor = OceanCard),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("reset_simulation_params")
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "Reset",
          tint = CyanNeon,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Reset to Baseline Swell Parameters", color = Color.White)
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ControlSlider(
  title: String,
  valueLabel: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit
) {
  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White
      )
      Text(
        text = valueLabel,
        style = MaterialTheme.typography.labelMedium,
        color = CyanNeon
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(
        thumbColor = CyanNeon,
        activeTrackColor = CyanNeon,
        inactiveTrackColor = OceanCardBorder
      )
    )
  }
}
