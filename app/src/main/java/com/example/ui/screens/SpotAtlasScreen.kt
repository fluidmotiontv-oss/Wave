package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BathymetryType
import com.example.model.SimulationParams
import com.example.model.SpotDifficulty
import com.example.model.WaveSpot
import com.example.network.HourlySwellPoint
import com.example.network.LiveSpotTelemetry
import com.example.network.MarineWeatherClient
import com.example.ui.components.CompassRose
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun SpotAtlasScreen(
  spots: List<WaveSpot>,
  currentParams: SimulationParams,
  marineClient: MarineWeatherClient = remember { MarineWeatherClient() },
  onSelectSpotToSimulate: (WaveSpot) -> Unit,
  onInjectLiveTelemetryToSim: (LiveSpotTelemetry, WaveSpot) -> Unit,
  onToggleBookmark: (String) -> Unit
) {
  val scope = rememberCoroutineScope()

  var selectedSpot by remember { mutableStateOf(spots.firstOrNull()) }
  var liveTelemetry by remember { mutableStateOf<LiveSpotTelemetry?>(null) }
  var isLoadingTelemetry by remember { mutableStateOf(false) }

  var searchQuery by remember { mutableStateOf("") }
  var selectedDifficultyFilter by remember { mutableStateOf<SpotDifficulty?>(null) }
  var selectedBathyFilter by remember { mutableStateOf<BathymetryType?>(null) }
  var showOnlyBookmarks by remember { mutableStateOf(false) }

  // Fetch live telemetry whenever selectedSpot changes
  LaunchedEffect(selectedSpot?.id) {
    selectedSpot?.let { spot ->
      isLoadingTelemetry = true
      val result = marineClient.fetchLiveTelemetry(spot)
      liveTelemetry = result.getOrNull()
      isLoadingTelemetry = false
    }
  }

  val filteredSpots = spots.filter { spot ->
    val matchesSearch = spot.name.contains(searchQuery, ignoreCase = true) ||
      spot.location.contains(searchQuery, ignoreCase = true) ||
      spot.country.contains(searchQuery, ignoreCase = true)
    val matchesDifficulty = selectedDifficultyFilter == null || spot.difficulty == selectedDifficultyFilter
    val matchesBathy = selectedBathyFilter == null || spot.bathymetry == selectedBathyFilter
    val matchesBookmark = !showOnlyBookmarks || spot.isBookmarked
    matchesSearch && matchesDifficulty && matchesBathy && matchesBookmark
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OceanDeep)
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    // Top Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "GLOBAL SURF SPOT INTELLIGENCE",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          letterSpacing = 1.sp
        )
        Text(
          text = "Real-time Open-Meteo marine swell & wind telemetry",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      IconButton(
        onClick = { showOnlyBookmarks = !showOnlyBookmarks },
        modifier = Modifier
          .testTag("filter_bookmarks")
          .clip(CircleShape)
          .background(if (showOnlyBookmarks) SovereignGold.copy(alpha = 0.2f) else OceanCard)
      ) {
        Icon(
          imageVector = if (showOnlyBookmarks) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
          contentDescription = "Saved Spots",
          tint = if (showOnlyBookmarks) SovereignGold else Color.White
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Live Spot Telemetry Hero Dashboard
    selectedSpot?.let { activeSpot ->
      LiveTelemetryHeroCard(
        spot = activeSpot,
        telemetry = liveTelemetry,
        isLoading = isLoadingTelemetry,
        onRefresh = {
          scope.launch {
            isLoadingTelemetry = true
            val result = marineClient.fetchLiveTelemetry(activeSpot)
            liveTelemetry = result.getOrNull()
            isLoadingTelemetry = false
          }
        },
        onInjectToSim = {
          liveTelemetry?.let { telem ->
            onInjectLiveTelemetryToSim(telem, activeSpot)
          } ?: onSelectSpotToSimulate(activeSpot)
        }
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("search_spots_input"),
      placeholder = { Text("Search spot, country, or reef type...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
      leadingIcon = {
        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = CyanNeon)
      },
      singleLine = true,
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = OceanCard,
        unfocusedContainerColor = OceanCard,
        focusedBorderColor = CyanNeon,
        unfocusedBorderColor = OceanCardBorder,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
      ),
      shape = RoundedCornerShape(12.dp)
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Filter Chips Row
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      item {
        FilterChip(
          label = "All Breaks",
          isSelected = selectedDifficultyFilter == null && selectedBathyFilter == null,
          onClick = {
            selectedDifficultyFilter = null
            selectedBathyFilter = null
          }
        )
      }
      items(BathymetryType.entries) { bathy ->
        FilterChip(
          label = bathy.label.split("/").first().trim(),
          isSelected = selectedBathyFilter == bathy,
          onClick = {
            selectedBathyFilter = if (selectedBathyFilter == bathy) null else bathy
          }
        )
      }
      items(SpotDifficulty.entries) { diff ->
        FilterChip(
          label = diff.label,
          isSelected = selectedDifficultyFilter == diff,
          onClick = {
            selectedDifficultyFilter = if (selectedDifficultyFilter == diff) null else diff
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Spots List
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(filteredSpots) { spot ->
        val isSelected = selectedSpot?.id == spot.id
        SpotCard(
          spot = spot,
          isSelected = isSelected,
          currentParams = currentParams,
          onSelect = { selectedSpot = spot },
          onSimulate = { onSelectSpotToSimulate(spot) },
          onToggleBookmark = { onToggleBookmark(spot.id) }
        )
      }
      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}

@Composable
private fun LiveTelemetryHeroCard(
  spot: WaveSpot,
  telemetry: LiveSpotTelemetry?,
  isLoading: Boolean,
  onRefresh: () -> Unit,
  onInjectToSim: () -> Unit
) {
  val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.4f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "PulseAlpha"
  )

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("live_telemetry_hero_card")
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.verticalGradient(
          colors = listOf(OceanCard, OceanMidnight)
        )
      )
      .border(1.dp, CyanNeon.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
      .padding(16.dp)
  ) {
    Column {
      // Top Status Bar: Live Feed Indicator + Refresh
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (telemetry?.isLiveNetworkData == true) Color(0xFF10B981).copy(alpha = pulseAlpha) else SovereignGold)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (telemetry?.isLiveNetworkData == true) "LIVE MARINE BUOY TELEMETRY" else "BASELINE TELEMETRY",
            style = MaterialTheme.typography.labelSmall,
            color = if (telemetry?.isLiveNetworkData == true) Color(0xFF10B981) else SovereignGold,
            letterSpacing = 0.5.sp
          )
        }

        IconButton(
          onClick = onRefresh,
          modifier = Modifier.size(28.dp).testTag("refresh_live_telemetry")
        ) {
          if (isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              color = CyanNeon,
              strokeWidth = 2.dp
            )
          } else {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh",
              tint = CyanNeon,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Spot Title & Location
      Text(
        text = spot.name,
        style = MaterialTheme.typography.titleLarge,
        color = Color.White
      )
      Text(
        text = "${spot.location} • GPS: ${spot.latitude}, ${spot.longitude} • ${telemetry?.timestamp ?: "Syncing..."}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 11.sp
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Real-time Swell & Wind Data Grid
      if (telemetry != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Live Swell Height & Period
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Waves, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Real-Time Swell", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
              text = String.format(Locale.US, "%.1f m (%.1f ft)", telemetry.waveHeightMeters, telemetry.waveHeightMeters * 3.28084f),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White
            )
            Text(
              text = "${telemetry.swellPeriodSec.toInt()}s @ ${telemetry.swellDirectionDeg.toInt()}°",
              style = MaterialTheme.typography.labelMedium,
              color = CyanNeon
            )
          }

          // Live Wind Speed & Direction
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Air, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Coastal Wind", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
              text = String.format(Locale.US, "%.0f kts", telemetry.windSpeedKnots),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "${telemetry.windDirectionDeg.toInt()}°",
                style = MaterialTheme.typography.labelMedium,
                color = SovereignGold
              )
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(4.dp))
                  .background(if (telemetry.isOffshore) Color(0xFF10B981).copy(alpha = 0.2f) else CoralAlert.copy(alpha = 0.2f))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = if (telemetry.isOffshore) "OFFSHORE" else "CROSS/ONSHORE",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (telemetry.isOffshore) Color(0xFF10B981) else CoralAlert,
                  fontSize = 9.sp
                )
              }
            }
          }

          // Compass Vector Rose
          CompassRose(
            swellDeg = telemetry.swellDirectionDeg,
            windDeg = telemetry.windDirectionDeg
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Hourly Swell Forecast Trend Chart (Next 12 Hours)
        if (telemetry.hourlyForecast.isNotEmpty()) {
          Text(
            text = "HOURLY SWELL TREND FORECAST",
            style = MaterialTheme.typography.labelSmall,
            color = SovereignGold,
            letterSpacing = 0.5.sp
          )
          Spacer(modifier = Modifier.height(6.dp))

          HourlySwellChart(
            points = telemetry.hourlyForecast,
            modifier = Modifier
              .fillMaxWidth()
              .height(55.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Inject to 3D Simulator Button
        Button(
          onClick = onInjectToSim,
          colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("inject_telemetry_to_sim_button"),
          shape = RoundedCornerShape(10.dp)
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = null,
            tint = OceanDeep,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Simulate Live Telemetry (${String.format(Locale.US, "%.1fm @ %.0fs", telemetry.waveHeightMeters, telemetry.swellPeriodSec)}) in 3D Lab",
            color = OceanDeep,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
          )
        }
      } else {
        // Loading placeholder
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          CircularProgressIndicator(color = CyanNeon, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          Spacer(modifier = Modifier.width(10.dp))
          Text("Querying Open-Meteo Marine API...", style = MaterialTheme.typography.bodySmall, color = Color.White)
        }
      }
    }
  }
}

@Composable
private fun HourlySwellChart(
  points: List<HourlySwellPoint>,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val count = points.size
    if (count < 2) return@Canvas

    val maxVal = points.maxOfOrNull { it.heightMeters }?.coerceAtLeast(1f) ?: 1f
    val barWidth = (w / count) - 4.dp.toPx()

    points.forEachIndexed { i, point ->
      val barH = ((point.heightMeters / maxVal) * (h - 14.dp.toPx())).coerceAtLeast(4f)
      val x = i * (w / count) + 2.dp.toPx()
      val y = h - barH - 2.dp.toPx()

      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(CyanNeon, Color(0xFF007791)),
          startY = y,
          endY = h
        ),
        topLeft = Offset(x, y),
        size = Size(barWidth, barH),
        cornerRadius = CornerRadius(3f, 3f)
      )
    }
  }
}

@Composable
private fun FilterChip(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else OceanCard)
      .border(1.dp, if (isSelected) CyanNeon else OceanCardBorder, RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 6.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun SpotCard(
  spot: WaveSpot,
  isSelected: Boolean,
  currentParams: SimulationParams,
  onSelect: () -> Unit,
  onSimulate: () -> Unit,
  onToggleBookmark: () -> Unit
) {
  val firingScore = spot.calculateConditionMatch(currentParams)

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("spot_card_${spot.id}")
      .clip(RoundedCornerShape(16.dp))
      .background(if (isSelected) OceanSurface else OceanCard)
      .border(
        1.dp,
        if (isSelected) CyanNeon else OceanCardBorder,
        RoundedCornerShape(16.dp)
      )
      .clickable(onClick = onSelect)
      .padding(14.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = spot.name,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
          )
          Text(
            text = "${spot.location}, ${spot.country}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (firingScore >= 75) CyanNeon.copy(alpha = 0.2f) else SovereignGold.copy(alpha = 0.2f))
              .padding(horizontal = 8.dp, vertical = 3.dp)
          ) {
            Text(
              text = "$firingScore% Match",
              style = MaterialTheme.typography.labelSmall,
              color = if (firingScore >= 75) CyanNeon else SovereignGold,
              fontSize = 11.sp
            )
          }

          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.size(32.dp).testTag("bookmark_${spot.id}")
          ) {
            Icon(
              imageVector = if (spot.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = "Bookmark",
              tint = if (spot.isBookmarked) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(OceanDeep)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(spot.difficulty.label, style = MaterialTheme.typography.labelSmall, color = SovereignGold, fontSize = 10.sp)
          }
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(OceanDeep)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(spot.bathymetry.label.split("/").first().trim(), style = MaterialTheme.typography.labelSmall, color = CyanNeon, fontSize = 10.sp)
          }
        }

        Text(
          text = "Tap to view live telemetry",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 10.sp
        )
      }
    }
  }
}
