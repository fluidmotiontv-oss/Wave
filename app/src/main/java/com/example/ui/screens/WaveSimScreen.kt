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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tsunami
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FluidDynamicsEngine
import com.example.model.FluidViscosity
import com.example.model.SimulationParams
import com.example.model.WaveSimViewMode
import com.example.model.WaveSpot
import com.example.ui.components.SwellPhysicsSimulatorCanvas
import com.example.ui.components.WaveControlsSheet
import com.example.ui.components.WaveScienceHUD
import com.example.ui.components.WaveSimulationCanvas
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold

@Composable
fun WaveSimScreen(
  params: SimulationParams,
  spots: List<WaveSpot>,
  activeSpot: WaveSpot?,
  fluidEngine: FluidDynamicsEngine,
  onParamsChange: (SimulationParams) -> Unit,
  onSelectSpot: (WaveSpot) -> Unit,
  onToggleBookmark: (String) -> Unit,
  onNavigateToLab: () -> Unit
) {
  var showControlsSheet by remember { mutableStateOf(false) }
  var viewMode by remember { mutableStateOf(WaveSimViewMode.OCEAN_BARREL) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(OceanDeep)
  ) {
    // 1. Interactive Fluid Dynamics & Wave Simulation Canvas
    if (viewMode == WaveSimViewMode.SWELL_HARMONICS) {
      SwellPhysicsSimulatorCanvas(modifier = Modifier.fillMaxSize())
    } else {
      WaveSimulationCanvas(
        params = params,
        fluidEngine = fluidEngine,
        viewMode = viewMode,
        modifier = Modifier.fillMaxSize()
      )
    }

    // 2. Top Header Bar & Mode Switcher
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
    ) {
      // Header Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(OceanDeep.copy(alpha = 0.95f), Color.Transparent)
            )
          )
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "WAVE",
              style = MaterialTheme.typography.titleLarge,
              color = Color.White
            )
            Text(
              text = "SOVEREIGN",
              style = MaterialTheme.typography.titleLarge,
              color = CyanNeon
            )
          }
          if (activeSpot != null) {
            Text(
              text = "Spot: ${activeSpot.name}",
              style = MaterialTheme.typography.bodySmall,
              color = SovereignGold,
              fontSize = 11.sp
            )
          } else {
            Text(
              text = "Coupled Fluid Physics Engine",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontSize = 11.sp
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (activeSpot != null) {
            IconButton(
              onClick = { onToggleBookmark(activeSpot.id) },
              modifier = Modifier.testTag("bookmark_active_spot")
            ) {
              Icon(
                imageVector = if (activeSpot.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = if (activeSpot.isBookmarked) SovereignGold else Color.White
              )
            }
          }

          IconButton(
            onClick = onNavigateToLab,
            modifier = Modifier.testTag("nav_to_hydro_lab")
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = "Hydro Lab",
              tint = CyanNeon
            )
          }
        }
      }

      // View Mode Switcher Chips (3D Barrel, Interactive Fluid Tank, Orbital Particles)
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(WaveSimViewMode.entries) { mode ->
          val isSelected = viewMode == mode
          Box(
            modifier = Modifier
              .testTag("view_mode_${mode.name}")
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) CyanNeon.copy(alpha = 0.22f) else OceanCard.copy(alpha = 0.85f))
              .border(
                1.dp,
                if (isSelected) CyanNeon else OceanCardBorder,
                RoundedCornerShape(10.dp)
              )
              .clickable { viewMode = mode }
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Waves,
                contentDescription = null,
                tint = if (isSelected) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = mode.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // Live Wave Science HUD Overlay
      WaveScienceHUD(
        params = params,
        onLightingChange = { onParamsChange(params.copy(lighting = it)) }
      )

      // Interactive Hint Banner
      Box(
        modifier = Modifier
          .padding(horizontal = 14.dp, vertical = 4.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(OceanDeep.copy(alpha = 0.75f))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.TouchApp,
            contentDescription = null,
            tint = CyanNeon,
            modifier = Modifier.size(12.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = when (viewMode) {
              WaveSimViewMode.OCEAN_BARREL -> "Touch water to displace waves. Drag to orbit 3D view."
              WaveSimViewMode.SWELL_HARMONICS -> "Drag canvas: Up/Down for Amplitude (A), Left/Right for Frequency (f)."
              WaveSimViewMode.FLUID_WAVE_TANK -> "Touch & drag water surface to propagate fluid waves & splashes."
              WaveSimViewMode.ORBITAL_PHYSICS -> "Subsurface water particles rotate in Airy orbital paths."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          )
        }
      }
    }

    // 3. Fluid Tank Interactive Tool Palette (visible when in Wave Tank mode)
    if (viewMode == WaveSimViewMode.FLUID_WAVE_TANK) {
      Column(
        modifier = Modifier
          .align(Alignment.CenterStart)
          .padding(start = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Tsunami Solitary Pulse Button
        Box(
          modifier = Modifier
            .testTag("action_tsunami_pulse")
            .clip(RoundedCornerShape(10.dp))
            .background(OceanCard.copy(alpha = 0.9f))
            .border(1.dp, SovereignGold, RoundedCornerShape(10.dp))
            .clickable { fluidEngine.triggerTsunamiPulse() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Tsunami,
              contentDescription = null,
              tint = SovereignGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Solitary Pulse", style = MaterialTheme.typography.labelSmall, color = Color.White)
          }
        }

        // Reef Obstacle Toggle Button
        val hasReef = fluidEngine.obstaclePositionIndex != null
        Box(
          modifier = Modifier
            .testTag("action_toggle_reef")
            .clip(RoundedCornerShape(10.dp))
            .background(if (hasReef) CyanNeon.copy(alpha = 0.25f) else OceanCard.copy(alpha = 0.9f))
            .border(1.dp, if (hasReef) CyanNeon else OceanCardBorder, RoundedCornerShape(10.dp))
            .clickable { fluidEngine.toggleReefObstacle() }
            .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Landscape,
              contentDescription = null,
              tint = if (hasReef) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (hasReef) "Reef Active" else "+ Add Reef",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White
            )
          }
        }

        // Viscosity Dropdown Chip
        Box(
          modifier = Modifier
            .testTag("action_cycle_viscosity")
            .clip(RoundedCornerShape(10.dp))
            .background(OceanCard.copy(alpha = 0.9f))
            .border(1.dp, OceanCardBorder, RoundedCornerShape(10.dp))
            .clickable {
              val allViscosities = FluidViscosity.entries
              val nextIdx = (allViscosities.indexOf(fluidEngine.viscosity) + 1) % allViscosities.size
              fluidEngine.viscosity = allViscosities[nextIdx]
            }
            .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
          Text(
            text = "Fluid: ${fluidEngine.viscosity.label.split(" ").first()}",
            style = MaterialTheme.typography.labelSmall,
            color = CyanNeon
          )
        }
      }
    }

    // 4. Floating Action Button for Hydrodynamic Controls
    FloatingActionButton(
      onClick = { showControlsSheet = true },
      containerColor = CyanNeon,
      contentColor = OceanDeep,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 16.dp, bottom = 96.dp)
        .testTag("open_wave_controls_fab")
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Tune,
          contentDescription = "Controls",
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Physics",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
      }
    }

    // 5. Bottom Horizontal Quick Spot Carousel
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomCenter)
        .padding(bottom = 12.dp)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, OceanDeep.copy(alpha = 0.94f))
          )
        )
        .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        items(spots) { spot ->
          val isSelected = activeSpot?.id == spot.id
          val matchScore = spot.calculateConditionMatch(params)

          Box(
            modifier = Modifier
              .testTag("quick_spot_${spot.id}")
              .clip(RoundedCornerShape(12.dp))
              .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else OceanCard.copy(alpha = 0.85f))
              .border(
                1.dp,
                if (isSelected) CyanNeon else OceanCardBorder,
                RoundedCornerShape(12.dp)
              )
              .clickable { onSelectSpot(spot) }
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = spot.name.split(" ").first(),
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(if (matchScore >= 75) CyanNeon else SovereignGold)
                    .size(6.dp)
                )
              }
              Text(
                text = "$matchScore% Firing",
                style = MaterialTheme.typography.bodySmall,
                color = if (matchScore >= 75) CyanNeon else SovereignGold,
                fontSize = 10.sp
              )
            }
          }
        }
      }
    }

    // 6. Controls Modal Bottom Sheet
    if (showControlsSheet) {
      WaveControlsSheet(
        params = params,
        spots = spots,
        onParamsChange = onParamsChange,
        onLoadSpot = { spot ->
          onSelectSpot(spot)
          showControlsSheet = false
        },
        onDismiss = { showControlsSheet = false }
      )
    }
  }
}
