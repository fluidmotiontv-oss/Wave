package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.BathymetryType
import com.example.model.FluidDynamicsEngine
import com.example.model.LightingPreset
import com.example.model.SimulationParams
import com.example.model.WavePhysics
import com.example.model.WaveSimViewMode
import com.example.ui.theme.CyanNeon
import kotlin.math.PI
import kotlin.math.sin

data class WaveLightingPalette(
  val skyTop: Color,
  val skyBottom: Color,
  val waterDeep: Color,
  val waterCrest: Color,
  val foamColor: Color,
  val glowColor: Color
)

@Composable
fun WaveSimulationCanvas(
  params: SimulationParams,
  fluidEngine: FluidDynamicsEngine,
  viewMode: WaveSimViewMode,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "WaveAnimation")

  val cycleDuration = (params.periodSeconds.coerceIn(5f, 24f) * 600).toInt()
  val animationProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = cycleDuration, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "WaveProgress"
  )

  // Real-time Physics Engine Frame Loop
  var physicsTick by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(Unit) {
    while (true) {
      withFrameNanos { timeNanos ->
        fluidEngine.update(1.0f)
        physicsTick += 0.05f
      }
    }
  }

  // Camera yaw & pitch for 3D barrel orbit mode
  var cameraYaw by remember { mutableFloatStateOf(0f) }
  var cameraPitch by remember { mutableFloatStateOf(0f) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .pointerInput(viewMode) {
        detectTapGestures { offset ->
          val normX = offset.x / size.width
          // Tap perturbation impulse into fluid
          fluidEngine.perturb(normX, -30f, 0.06f)
        }
      }
      .pointerInput(viewMode) {
        detectDragGestures { change, dragAmount ->
          change.consume()
          if (viewMode == WaveSimViewMode.OCEAN_BARREL) {
            cameraYaw = (cameraYaw + dragAmount.x * 0.005f).coerceIn(-0.6f, 0.6f)
            cameraPitch = (cameraPitch + dragAmount.y * 0.003f).coerceIn(-0.4f, 0.4f)
          }
          // Interactive fluid displacement on drag
          val normX = change.position.x / size.width
          fluidEngine.perturb(normX, dragAmount.y * 1.5f, 0.08f)
        }
      }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      when (viewMode) {
        WaveSimViewMode.OCEAN_BARREL -> {
          drawOceanBarrel3D(
            params = params,
            fluidEngine = fluidEngine,
            progress = animationProgress,
            yaw = cameraYaw,
            pitch = cameraPitch
          )
        }
        WaveSimViewMode.FLUID_WAVE_TANK -> {
          drawFluidWaveTank(
            params = params,
            fluidEngine = fluidEngine,
            progress = animationProgress,
            time = physicsTick
          )
        }
        WaveSimViewMode.ORBITAL_PHYSICS -> {
          drawOrbitalParticleField(
            params = params,
            fluidEngine = fluidEngine,
            progress = animationProgress,
            time = physicsTick
          )
        }
        WaveSimViewMode.SWELL_HARMONICS -> {
          drawFluidWaveTank(
            params = params,
            fluidEngine = fluidEngine,
            progress = animationProgress,
            time = physicsTick
          )
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Mode 1: 3D Ocean Plunging Barrel Simulation
// -------------------------------------------------------------
private fun DrawScope.drawOceanBarrel3D(
  params: SimulationParams,
  fluidEngine: FluidDynamicsEngine,
  progress: Float,
  yaw: Float,
  pitch: Float
) {
  val width = size.width
  val height = size.height

  val palette = getLightingPalette(params.lighting)
  val skyTop = palette.skyTop
  val skyBottom = palette.skyBottom
  val waterDeep = palette.waterDeep
  val waterCrest = palette.waterCrest
  val foamColor = palette.foamColor
  val glowColor = palette.glowColor

  // Sky / Horizon gradient
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(skyTop, skyBottom),
      startY = 0f,
      endY = height * 0.55f
    )
  )

  // Distant horizon swell ripples
  val horizonY = height * 0.42f + pitch * 120f
  for (i in 0..4) {
    val swellOffset = (progress + i * 0.2f) % 1f
    val swellY = horizonY + i * 22f + sin(swellOffset * 2 * PI).toFloat() * 6f
    drawLine(
      color = waterDeep.copy(alpha = 0.35f + i * 0.1f),
      start = Offset(0f, swellY),
      end = Offset(width, swellY),
      strokeWidth = 3f + i * 1.5f
    )
  }

  val scaleFactor = (params.waveHeightMeters / 4f).coerceIn(0.4f, 2.8f)
  val barrelOpenness = WavePhysics.calculateBarrelOpenness(params)
  val isOffshore = WavePhysics.isOffshoreWind(params.swellDirectionDeg, params.windDirectionDeg)

  val yawShiftX = yaw * width * 0.6f
  val crestBaseX = width * 0.42f + yawShiftX
  val crestBaseY = height * 0.50f - (scaleFactor * 120f) + pitch * 80f
  val troughY = height * 0.78f

  // Wave Face Body Path
  val waveBodyPath = Path().apply {
    moveTo(0f, height)
    lineTo(0f, horizonY + 30f)
    cubicTo(
      width * 0.20f + yawShiftX * 0.5f, horizonY + 40f,
      crestBaseX - 120f * scaleFactor, crestBaseY + 60f * scaleFactor,
      crestBaseX, crestBaseY
    )
    val curlExtentX = crestBaseX + (180f * scaleFactor * barrelOpenness)
    val curlLipY = crestBaseY + (130f * scaleFactor)
    cubicTo(
      crestBaseX + 60f * scaleFactor, crestBaseY - 30f * scaleFactor,
      curlExtentX, crestBaseY + 30f * scaleFactor,
      curlExtentX, curlLipY
    )
    lineTo(width, troughY + 40f)
    lineTo(width, height)
    close()
  }

  drawPath(
    path = waveBodyPath,
    brush = Brush.verticalGradient(
      colors = listOf(waterCrest, waterDeep, Color(0xFF030914)),
      startY = crestBaseY - 40f,
      endY = height
    )
  )

  // Hollow Barrel Cavity
  val barrelWidth = 140f * scaleFactor * barrelOpenness
  val barrelHeight = 110f * scaleFactor
  val barrelCenterX = crestBaseX + 50f * scaleFactor
  val barrelCenterY = crestBaseY + 70f * scaleFactor

  val barrelPath = Path().apply {
    moveTo(crestBaseX, crestBaseY)
    cubicTo(
      crestBaseX + barrelWidth * 0.6f, crestBaseY - 20f * scaleFactor,
      barrelCenterX + barrelWidth * 0.7f, barrelCenterY - barrelHeight * 0.3f,
      barrelCenterX + barrelWidth * 0.6f, barrelCenterY + barrelHeight * 0.5f
    )
    cubicTo(
      barrelCenterX + barrelWidth * 0.2f, barrelCenterY + barrelHeight * 0.7f,
      crestBaseX - 30f, barrelCenterY + barrelHeight * 0.6f,
      crestBaseX - 20f, crestBaseY + 40f
    )
    close()
  }

  drawPath(
    path = barrelPath,
    brush = Brush.radialGradient(
      colors = listOf(Color(0xFF01060D), waterDeep.copy(alpha = 0.9f), Color.Transparent),
      center = Offset(barrelCenterX, barrelCenterY),
      radius = barrelWidth * 0.9f
    )
  )

  // Fluid Spring Coupled Surface Ripples overlaid on wave face
  val columnStep = width / fluidEngine.columnCount
  val surfacePath = Path()
  var hasStarted = false
  for (i in 0 until fluidEngine.columnCount) {
    val x = i * columnStep
    val col = fluidEngine.columns[i]
    if (x in (crestBaseX - 180f)..(crestBaseX + 220f)) {
      val y = troughY - 40f + col.height
      if (!hasStarted) {
        surfacePath.moveTo(x, y)
        hasStarted = true
      } else {
        surfacePath.lineTo(x, y)
      }
    }
  }
  if (hasStarted) {
    drawPath(
      path = surfacePath,
      color = glowColor.copy(alpha = 0.75f),
      style = Stroke(width = 2.5f, cap = StrokeCap.Round)
    )
  }

  // Pitching Lip Curtain
  val lipTipX = crestBaseX + (170f * scaleFactor * barrelOpenness)
  val lipTipY = crestBaseY + (125f * scaleFactor)

  val lipPath = Path().apply {
    moveTo(crestBaseX - 10f, crestBaseY - 10f)
    cubicTo(
      crestBaseX + 50f * scaleFactor, crestBaseY - 35f * scaleFactor,
      lipTipX + 10f, crestBaseY + 20f * scaleFactor,
      lipTipX, lipTipY
    )
    lineTo(lipTipX - 8f, lipTipY + 12f)
    cubicTo(
      lipTipX - 10f, crestBaseY + 30f * scaleFactor,
      crestBaseX + 35f * scaleFactor, crestBaseY - 10f,
      crestBaseX - 10f, crestBaseY
    )
    close()
  }

  drawPath(
    path = lipPath,
    brush = Brush.linearGradient(
      colors = listOf(foamColor, glowColor, waterCrest.copy(alpha = 0.8f)),
      start = Offset(crestBaseX, crestBaseY),
      end = Offset(lipTipX, lipTipY)
    )
  )

  // Impact Boil & Explosive Whitewater
  val impactX = lipTipX - 15f
  val impactY = troughY + 15f

  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(foamColor.copy(alpha = 0.95f), foamColor.copy(alpha = 0.4f), Color.Transparent),
      center = Offset(impactX, impactY),
      radius = 70f * scaleFactor
    ),
    center = Offset(impactX, impactY),
    radius = 70f * scaleFactor
  )

  // Airborne Spray Particles
  val sprayCount = if (isOffshore) (params.windSpeedKnots * 2f).toInt().coerceIn(15, 65) else 10
  val sprayDirectionX = if (isOffshore) -1f else 0.8f

  for (p in 0 until sprayCount) {
    val pOffset = (progress * 2.2f + p * (1f / sprayCount)) % 1f
    val originX = crestBaseX + (p * 5f * scaleFactor)
    val originY = crestBaseY + sin(p.toDouble()).toFloat() * 15f

    val particleX = originX + (sprayDirectionX * pOffset * 180f * (params.windSpeedKnots / 15f))
    val particleY = originY - (pOffset * 90f) + (pOffset * pOffset * 35f)
    val particleAlpha = (1f - pOffset).coerceIn(0f, 1f) * 0.85f

    drawCircle(
      color = foamColor.copy(alpha = particleAlpha),
      radius = (2.5f * (1f - pOffset * 0.5f)).coerceAtLeast(1f),
      center = Offset(particleX, particleY)
    )
  }

  // Interactive Touch Splash Droplets from Fluid Engine
  fluidEngine.particles.forEach { splash ->
    val px = splash.x * width
    val py = troughY + (splash.y * height)
    drawCircle(
      color = foamColor.copy(alpha = splash.alpha),
      radius = splash.radius,
      center = Offset(px, py)
    )
  }

  // Seabed Bathymetric Contour
  val shelfPath = Path().apply {
    moveTo(0f, height)
    lineTo(0f, height - 35f)
    when (params.bathymetry) {
      BathymetryType.SHALLOW_REEF_SLAB -> {
        lineTo(width * 0.35f, height - 38f)
        lineTo(width * 0.45f, height - 15f)
        lineTo(width, height - 12f)
      }
      BathymetryType.DEEP_CANYON -> {
        lineTo(width * 0.30f, height - 45f)
        lineTo(width * 0.50f, height - 85f)
        lineTo(width * 0.70f, height - 30f)
        lineTo(width, height - 25f)
      }
      BathymetryType.POINT_BREAK_LEDGE -> {
        lineTo(width * 0.20f, height - 50f)
        lineTo(width * 0.80f, height - 15f)
        lineTo(width, height - 10f)
      }
      BathymetryType.SANDBAR_BEACH -> {
        lineTo(width * 0.40f, height - 25f)
        lineTo(width * 0.60f, height - 22f)
        lineTo(width, height - 15f)
      }
    }
    lineTo(width, height)
    close()
  }

  drawPath(
    path = shelfPath,
    color = Color(0xFF03070D).copy(alpha = 0.85f)
  )
}

// -------------------------------------------------------------
// Mode 2: Interactive Fluid Wave Tank / Flume
// -------------------------------------------------------------
private fun DrawScope.drawFluidWaveTank(
  params: SimulationParams,
  fluidEngine: FluidDynamicsEngine,
  progress: Float,
  time: Float
) {
  val width = size.width
  val height = size.height

  val palette = getLightingPalette(params.lighting)
  val skyTop = palette.skyTop
  val waterDeep = palette.waterDeep
  val waterCrest = palette.waterCrest
  val foamColor = palette.foamColor
  val glowColor = palette.glowColor

  // Tank background
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(skyTop, Color(0xFF071424)),
      startY = 0f,
      endY = height
    )
  )

  // Tank glass flume frame grid
  val baseWaterY = height * 0.52f
  val tankBedY = height * 0.88f

  for (gx in 0..10) {
    val x = gx * (width / 10f)
    drawLine(
      color = Color(0xFF1E3A5F).copy(alpha = 0.35f),
      start = Offset(x, baseWaterY - 120f),
      end = Offset(x, tankBedY),
      strokeWidth = 1f
    )
  }

  // Draw continuous water surface mesh from 100 spring columns
  val columnStep = width / (fluidEngine.columnCount - 1)
  val waterPolygon = Path().apply {
    moveTo(0f, tankBedY)
    lineTo(0f, baseWaterY + fluidEngine.columns[0].height)

    for (i in 1 until fluidEngine.columnCount) {
      val x = i * columnStep
      val y = baseWaterY + fluidEngine.columns[i].height
      lineTo(x, y)
    }

    lineTo(width, tankBedY)
    close()
  }

  // Render water volume
  drawPath(
    path = waterPolygon,
    brush = Brush.verticalGradient(
      colors = listOf(waterCrest.copy(alpha = 0.75f), waterDeep.copy(alpha = 0.95f), Color(0xFF020710)),
      startY = baseWaterY - 80f,
      endY = tankBedY
    )
  )

  // Render bright water surface outline
  val surfaceOutline = Path().apply {
    moveTo(0f, baseWaterY + fluidEngine.columns[0].height)
    for (i in 1 until fluidEngine.columnCount) {
      val x = i * columnStep
      val y = baseWaterY + fluidEngine.columns[i].height
      lineTo(x, y)
    }
  }
  drawPath(
    path = surfaceOutline,
    brush = Brush.horizontalGradient(
      colors = listOf(glowColor, foamColor, glowColor)
    ),
    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
  )

  // Render Reef Obstacle if active
  fluidEngine.obstaclePositionIndex?.let { obsIdx ->
    val obsX = obsIdx * columnStep
    val reefWidth = 36f
    val reefHeight = 85f
    val reefPath = Path().apply {
      moveTo(obsX - reefWidth / 2f, tankBedY)
      lineTo(obsX - reefWidth * 0.3f, tankBedY - reefHeight)
      lineTo(obsX + reefWidth * 0.3f, tankBedY - reefHeight)
      lineTo(obsX + reefWidth / 2f, tankBedY)
      close()
    }
    drawPath(
      path = reefPath,
      color = Color(0xFF334155)
    )
    drawPath(
      path = reefPath,
      color = Color(0xFF00F0FF).copy(alpha = 0.4f),
      style = Stroke(width = 2f)
    )
  }

  // Render interactive splash droplets
  fluidEngine.particles.forEach { p ->
    val px = p.x * width
    val py = baseWaterY + (p.y * height)
    drawCircle(
      color = foamColor.copy(alpha = p.alpha),
      radius = p.radius,
      center = Offset(px, py)
    )
  }

  // Flume Tank Bed
  drawRect(
    color = Color(0xFF06101D),
    topLeft = Offset(0f, tankBedY),
    size = androidx.compose.ui.geometry.Size(width, height - tankBedY)
  )
  drawLine(
    color = Color(0xFF224B7A),
    start = Offset(0f, tankBedY),
    end = Offset(width, tankBedY),
    strokeWidth = 3f
  )
}

// -------------------------------------------------------------
// Mode 3: Subsurface Orbital Particle Flow Field
// -------------------------------------------------------------
private fun DrawScope.drawOrbitalParticleField(
  params: SimulationParams,
  fluidEngine: FluidDynamicsEngine,
  progress: Float,
  time: Float
) {
  val width = size.width
  val height = size.height

  val palette = getLightingPalette(params.lighting)
  val waterDeep = palette.waterDeep
  val waterCrest = palette.waterCrest
  val glowColor = palette.glowColor

  // Deep basin background
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0xFF040A14), waterDeep, Color(0xFF02060C))
    )
  )

  val surfaceY = height * 0.38f
  val bedY = height * 0.85f

  if (fluidEngine.tracers.isEmpty()) {
    fluidEngine.initializeTracers(width, surfaceY, bedY)
  }

  fluidEngine.updateTracers(params.waveHeightMeters, params.periodSeconds, time)

  // Draw wave surface profile
  val wavePath = Path()
  val k = 2 * PI.toFloat() / (width * 0.6f)
  val omega = 2 * PI.toFloat() / params.periodSeconds.coerceAtLeast(4f)
  val amplitude = params.waveHeightMeters * 16f

  for (step in 0..100) {
    val x = step * (width / 100f)
    val y = surfaceY - amplitude * sin(k * x - omega * time)
    if (step == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
  }

  drawPath(
    path = wavePath,
    color = waterCrest,
    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
  )

  // Draw Orbital Particle Trajectories (Circular / Elliptical paths)
  fluidEngine.tracers.forEach { tracer ->
    // Draw orbital path orbit ellipse
    val depthRatio = tracer.depthRatio
    val horizRadius = (amplitude * (1f - depthRatio * 0.6f)).coerceAtLeast(2f)
    val vertRadius = (amplitude * (1f - depthRatio * 0.88f)).coerceAtLeast(1f)

    drawOval(
      color = Color(0xFF224B7A).copy(alpha = 0.35f),
      topLeft = Offset(tracer.originX - horizRadius, tracer.originY - vertRadius),
      size = androidx.compose.ui.geometry.Size(horizRadius * 2f, vertRadius * 2f),
      style = Stroke(width = 1f)
    )

    // Draw active moving particle tracer
    drawCircle(
      color = if (depthRatio < 0.3f) CyanNeon else glowColor.copy(alpha = 0.75f),
      radius = (4.5f - depthRatio * 2f).coerceAtLeast(2f),
      center = Offset(tracer.currentX, tracer.currentY)
    )
  }

  // Seabed
  drawRect(
    color = Color(0xFF03070E),
    topLeft = Offset(0f, bedY),
    size = androidx.compose.ui.geometry.Size(width, height - bedY)
  )
  drawLine(
    color = Color(0xFF1E3A5F),
    start = Offset(0f, bedY),
    end = Offset(width, bedY),
    strokeWidth = 2.5f
  )
}

private fun getLightingPalette(preset: LightingPreset): WaveLightingPalette {
  return when (preset) {
    LightingPreset.BIOLUMINESCENT_NIGHT -> WaveLightingPalette(
      skyTop = Color(0xFF030A14), skyBottom = Color(0xFF081C30),
      waterDeep = Color(0xFF0A2240), waterCrest = Color(0xFF00F0FF),
      foamColor = Color(0xFFE2F9FF), glowColor = Color(0xFF4DEEEA)
    )
    LightingPreset.SUNSET_AMBER -> WaveLightingPalette(
      skyTop = Color(0xFF240D1E), skyBottom = Color(0xFF7A2938),
      waterDeep = Color(0xFF421C2B), waterCrest = Color(0xFFFF9E00),
      foamColor = Color(0xFFFFF1D6), glowColor = Color(0xFFFFD700)
    )
    LightingPreset.NOON_CYAN -> WaveLightingPalette(
      skyTop = Color(0xFF0B2447), skyBottom = Color(0xFF19376D),
      waterDeep = Color(0xFF0F4C75), waterCrest = Color(0xFF3282B8),
      foamColor = Color(0xFFF1F5F9), glowColor = Color(0xFFBBE1FA)
    )
    LightingPreset.STORM_SURGE -> WaveLightingPalette(
      skyTop = Color(0xFF0B1118), skyBottom = Color(0xFF1B2430),
      waterDeep = Color(0xFF1E293B), waterCrest = Color(0xFF64748B),
      foamColor = Color(0xFFCBD5E1), glowColor = Color(0xFF94A3B8)
    )
    LightingPreset.DEEP_TRENCH -> WaveLightingPalette(
      skyTop = Color(0xFF02060D), skyBottom = Color(0xFF05101F),
      waterDeep = Color(0xFF081A33), waterCrest = Color(0xFF00C4D8),
      foamColor = Color(0xFFD6F5FF), glowColor = Color(0xFF007791)
    )
  }
}
