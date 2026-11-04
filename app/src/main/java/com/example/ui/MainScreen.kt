package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.audio.OceanAudioEngine
import com.example.data.SovereignLibraryRepository
import com.example.data.WaveSpotRepository
import com.example.model.FluidDynamicsEngine
import com.example.model.SimulationParams
import com.example.model.WaveSpot
import com.example.navigation.Screen
import com.example.ui.components.WwdwsMiniPlayerBar
import com.example.ui.screens.HydroLabScreen
import com.example.ui.screens.OceanRadioScreen
import com.example.ui.screens.SovereignLibraryScreen
import com.example.ui.screens.SpotAtlasScreen
import com.example.ui.screens.WaveSimScreen
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
  // Repositories & State
  val spotRepository = remember { WaveSpotRepository() }
  val libraryRepository = remember { SovereignLibraryRepository() }
  val audioEngine = remember { OceanAudioEngine() }
  val fluidEngine = remember { FluidDynamicsEngine() }

  DisposableEffect(Unit) {
    onDispose {
      audioEngine.release()
    }
  }

  val spots by spotRepository.spots.collectAsState()
  val tiers by libraryRepository.tiers.collectAsState()

  // Navigation State with hash route tracking
  var currentScreen by remember { mutableStateOf(Screen.WAVE_SIM) }
  var showNavMenuSheet by remember { mutableStateOf(false) }

  // Active Simulation parameters
  var simParams by remember { mutableStateOf(SimulationParams()) }
  var activeSpot by remember { mutableStateOf<WaveSpot?>(spots.firstOrNull()) }

  // Handle Back Button: Return to Home / Sim screen if on secondary view
  BackHandler(enabled = currentScreen != Screen.WAVE_SIM) {
    currentScreen = Screen.WAVE_SIM
  }

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars),
    containerColor = OceanDeep,
    bottomBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
      ) {
        if (currentScreen != Screen.OCEAN_RADIO) {
          WwdwsMiniPlayerBar(
            audioEngine = audioEngine,
            onOpenRadioStudio = { currentScreen = Screen.OCEAN_RADIO }
          )
        }
        NavigationBar(
          modifier = Modifier.testTag("main_bottom_nav"),
          containerColor = OceanMidnight,
          tonalElevation = 8.dp
        ) {
        Screen.entries.forEach { screen ->
          val isSelected = currentScreen == screen
          NavigationBarItem(
            selected = isSelected,
            onClick = { currentScreen = screen },
            icon = {
              Icon(
                imageVector = screen.icon,
                contentDescription = screen.title
              )
            },
            label = {
              Text(
                text = screen.title,
                style = MaterialTheme.typography.labelSmall
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = OceanDeep,
              selectedTextColor = CyanNeon,
              indicatorColor = CyanNeon,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag("nav_item_${screen.route}")
          )
        }
      }
    }
  }
) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
      // Screen Content with smooth fade transitions
      AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "ScreenTransition"
      ) { screen ->
        when (screen) {
          Screen.WAVE_SIM -> {
            WaveSimScreen(
              params = simParams,
              spots = spots,
              activeSpot = activeSpot,
              fluidEngine = fluidEngine,
              onParamsChange = { newParams -> simParams = newParams },
              onSelectSpot = { spot ->
                activeSpot = spot
                simParams = simParams.copy(
                  waveHeightMeters = spot.defaultHeightMeters,
                  periodSeconds = spot.defaultPeriodSec,
                  swellDirectionDeg = spot.idealSwellDirectionDeg,
                  windDirectionDeg = spot.idealWindDirectionDeg,
                  bathymetry = spot.bathymetry,
                  tide = spot.tideRecommendation
                )
              },
              onToggleBookmark = { spotId -> spotRepository.toggleBookmark(spotId) },
              onNavigateToLab = { currentScreen = Screen.HYDRO_LAB }
            )
          }

          Screen.SPOT_ATLAS -> {
            SpotAtlasScreen(
              spots = spots,
              currentParams = simParams,
              onSelectSpotToSimulate = { spot ->
                activeSpot = spot
                simParams = simParams.copy(
                  waveHeightMeters = spot.defaultHeightMeters,
                  periodSeconds = spot.defaultPeriodSec,
                  swellDirectionDeg = spot.idealSwellDirectionDeg,
                  windDirectionDeg = spot.idealWindDirectionDeg,
                  bathymetry = spot.bathymetry,
                  tide = spot.tideRecommendation
                )
                currentScreen = Screen.WAVE_SIM
              },
              onInjectLiveTelemetryToSim = { telem, spot ->
                activeSpot = spot
                simParams = simParams.copy(
                  waveHeightMeters = telem.waveHeightMeters,
                  periodSeconds = telem.swellPeriodSec,
                  swellDirectionDeg = telem.swellDirectionDeg,
                  windSpeedKnots = telem.windSpeedKnots,
                  windDirectionDeg = telem.windDirectionDeg,
                  bathymetry = spot.bathymetry,
                  tide = spot.tideRecommendation
                )
                currentScreen = Screen.WAVE_SIM
              },
              onToggleBookmark = { spotId -> spotRepository.toggleBookmark(spotId) }
            )
          }

          Screen.SOVEREIGN_LIBRARY -> {
            SovereignLibraryScreen(
              tiers = tiers,
              onMarkChapterCompleted = { chId -> libraryRepository.markChapterCompleted(chId) },
              onToggleChapterBookmark = { chId -> libraryRepository.toggleChapterBookmark(chId) }
            )
          }

          Screen.OCEAN_RADIO -> {
            OceanRadioScreen(audioEngine = audioEngine)
          }

          Screen.HYDRO_LAB -> {
            HydroLabScreen()
          }
        }
      }

      // Floating Quick Route Menu Button in corner for direct HashRouter-style navigation
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 10.dp, end = 12.dp)
      ) {
        IconButton(
          onClick = { showNavMenuSheet = true },
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(OceanMidnight.copy(alpha = 0.85f))
            .border(1.dp, CyanNeon.copy(alpha = 0.5f), CircleShape)
            .testTag("open_route_menu_button")
        ) {
          Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Navigation Menu",
            tint = CyanNeon,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }

  // Quick HashRouter Navigation Menu Modal
  if (showNavMenuSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showNavMenuSheet = false },
      sheetState = sheetState,
      containerColor = OceanMidnight
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "APPLICATION ROUTER MENU",
              style = MaterialTheme.typography.titleLarge,
              color = Color.White
            )
            Text(
              text = "Direct route switching across all application modules",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          IconButton(
            onClick = { showNavMenuSheet = false },
            modifier = Modifier.testTag("close_router_menu")
          ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Screen.entries.forEach { screen ->
          val isCurrent = currentScreen == screen
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("route_link_${screen.route}")
              .padding(vertical = 4.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (isCurrent) CyanNeon.copy(alpha = 0.18f) else OceanCard)
              .border(1.dp, if (isCurrent) CyanNeon else OceanCardBorder, RoundedCornerShape(12.dp))
              .clickable {
                currentScreen = screen
                showNavMenuSheet = false
              }
              .padding(14.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = screen.icon,
                  contentDescription = null,
                  tint = if (isCurrent) CyanNeon else Color.White,
                  modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = screen.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                  )
                  Text(
                    text = screen.route,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              // Hash route pill tag
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(if (isCurrent) CyanNeon.copy(alpha = 0.25f) else OceanSurface)
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Tag,
                    contentDescription = null,
                    tint = if (isCurrent) CyanNeon else SovereignGold,
                    modifier = Modifier.size(11.dp)
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = screen.hash,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) CyanNeon else SovereignGold
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
