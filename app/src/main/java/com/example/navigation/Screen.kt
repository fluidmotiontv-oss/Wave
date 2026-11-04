package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(
  val route: String,
  val hash: String,
  val title: String,
  val icon: ImageVector
) {
  WAVE_SIM("wave_sim", "#/sim", "Wave Sim", Icons.Default.Waves),
  SPOT_ATLAS("spot_atlas", "#/spots", "Spot Atlas", Icons.Default.Explore),
  SOVEREIGN_LIBRARY("sovereign_library", "#/library", "Library", Icons.Default.AutoStories),
  OCEAN_RADIO("ocean_radio", "#/radio", "Radio", Icons.Default.GraphicEq),
  HYDRO_LAB("hydro_lab", "#/lab", "Hydro Lab", Icons.Default.Calculate);

  companion object {
    fun fromHash(hash: String): Screen {
      return entries.find { it.hash.equals(hash, ignoreCase = true) || it.route.equals(hash, ignoreCase = true) } ?: WAVE_SIM
    }
  }
}
