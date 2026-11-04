package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WavePhysics
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SpaceGrotesk
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

@Composable
fun SwellPhysicsSimulatorCanvas(
  modifier: Modifier = Modifier
) {
  // Wave Swell Parameters
  var amplitudeMeters by remember { mutableFloatStateOf(2.5f) } // A: 0.2m to 10m (H = 2A: 0.4m to 20m)
  var frequencyHz by remember { mutableFloatStateOf(0.0714f) } // f: 0.04 Hz to 0.25 Hz (Period T: 4s to 25s)
  var enableSecondarySwell by remember { mutableStateOf(false) }
  var secondaryAmplitudeMeters by remember { mutableFloatStateOf(1.2f) }
  var secondaryFrequencyHz by remember { mutableFloatStateOf(0.10f) }
  var enableStokesPeaking by remember { mutableStateOf(true) }
  var waterDepthMeters by remember { mutableFloatStateOf(45f) } // Depth: 5m to 80m

  var showControlsPanel by remember { mutableStateOf(true) }

  // Continuous physics animation time ticker
  var simTimeSec by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(Unit) {
    var lastNanos = 0L
    while (true) {
      withFrameNanos { nowNanos ->
        if (lastNanos != 0L) {
          val dt = (nowNanos - lastNanos) * 1e-9f
          simTimeSec += dt
        }
        lastNanos = nowNanos
      }
    }
  }

  // Calculated hydrodynamic variables
  val periodSec = 1f / frequencyHz.coerceAtLeast(0.001f)
  // Deep-water wavelength L0 = (g / (2pi)) * T^2
  val deepWavelengthMeters = (WavePhysics.GRAVITY / (2f * PI.toFloat())) * (periodSec * periodSec)
  // Dispersion correction for water depth d: k * d
  val kDeep = (2f * PI.toFloat()) / deepWavelengthMeters.coerceAtLeast(1f)
  val shallowFactor = sqrt(tanh(kDeep * waterDepthMeters).toDouble()).toFloat()
  val effectiveWavelengthMeters = deepWavelengthMeters * shallowFactor.coerceIn(0.2f, 1.0f)
  val effectiveCelerityMS = effectiveWavelengthMeters * frequencyHz
  val waveHeightMeters = amplitudeMeters * 2f
  val steepness = waveHeightMeters / effectiveWavelengthMeters.coerceAtLeast(1f)
  val isMichellLimitExceeded = steepness >= 0.142f // Michell 1/7 breaking threshold

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(OceanDeep)
  ) {
    // 1. Interactive Canvas Simulation Layer
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            // Tap perturbation: increases localized amplitude temporarily
            amplitudeMeters = (amplitudeMeters + 0.3f).coerceIn(0.2f, 10f)
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, dragAmount ->
            change.consume()
            // Drag vertically -> adjust amplitude
            val deltaAmp = -dragAmount.y * 0.015f
            amplitudeMeters = (amplitudeMeters + deltaAmp).coerceIn(0.2f, 10f)

            // Drag horizontally -> adjust frequency
            val deltaFreq = dragAmount.x * 0.0003f
            frequencyHz = (frequencyHz + deltaFreq).coerceIn(0.04f, 0.25f)
          }
        }
    ) {
      drawSwellPhysics(
        timeSec = simTimeSec,
        amplitudeM = amplitudeMeters,
        frequencyHz = frequencyHz,
        wavelengthM = effectiveWavelengthMeters,
        depthM = waterDepthMeters,
        enableSecondary = enableSecondarySwell,
        secAmpM = secondaryAmplitudeMeters,
        secFreqHz = secondaryFrequencyHz,
        enableStokes = enableStokesPeaking,
        isBreaking = isMichellLimitExceeded
      )
    }

    // 2. Live Physics HUD Overlay (Top)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Waves,
              contentDescription = null,
              tint = CyanNeon,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "SWELL HARMONIC SIMULATOR",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontFamily = SpaceGrotesk,
              letterSpacing = 1.sp
            )
          }
          Text(
            text = "Interactive parametric ocean swell wave mechanics",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        IconButton(
          onClick = { showControlsPanel = !showControlsPanel },
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(OceanCard)
            .border(1.dp, OceanCardBorder, RoundedCornerShape(8.dp))
            .testTag("toggle_swell_controls")
        ) {
          Icon(
            imageVector = Icons.Default.Tune,
            contentDescription = "Parameters",
            tint = CyanNeon,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Live Parametric Readout Chips
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Amplitude / Height Chip
        PhysicsMetricChip(
          label = "Amplitude (A)",
          value = String.format(Locale.US, "%.1fm (H=%.1fm)", amplitudeMeters, waveHeightMeters),
          color = CyanNeon,
          modifier = Modifier.weight(1f)
        )
        // Frequency / Period Chip
        PhysicsMetricChip(
          label = "Frequency (f)",
          value = String.format(Locale.US, "%.3f Hz (%.1fs)", frequencyHz, periodSec),
          color = SovereignGold,
          modifier = Modifier.weight(1f)
        )
        // Wavelength Chip
        PhysicsMetricChip(
          label = "Wavelength (λ)",
          value = String.format(Locale.US, "%.0f m", effectiveWavelengthMeters),
          color = Color(0xFF38BDF8),
          modifier = Modifier.weight(1f)
        )
      }

      // Michell Steepness Warning Banner if wave is oversteepened
      if (isMichellLimitExceeded) {
        Spacer(modifier = Modifier.height(6.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CoralAlert.copy(alpha = 0.2f))
            .border(1.dp, CoralAlert, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Michell Stability Limit Exceeded (H/λ = ${String.format(Locale.US, "%.3f", steepness)} ≥ 0.142) • Wave Pitching / Breaking!",
              style = MaterialTheme.typography.labelSmall,
              color = CoralAlert,
              fontFamily = SpaceGrotesk
            )
          }
        }
      }
    }

    // 3. Floating Interactive Sliders & Parameter Controller
    AnimatedVisibility(
      visible = showControlsPanel,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 76.dp)
        .padding(horizontal = 14.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(OceanMidnight.copy(alpha = 0.94f))
          .border(1.dp, CyanNeon.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
          .padding(14.dp)
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "SWELL PARAMETER CONTROLS",
              style = MaterialTheme.typography.labelSmall,
              color = CyanNeon,
              fontFamily = SpaceGrotesk,
              letterSpacing = 0.8.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Drag on canvas to adjust A & f", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(
                onClick = {
                  amplitudeMeters = 2.5f
                  frequencyHz = 0.0714f
                  enableSecondarySwell = false
                },
                modifier = Modifier.size(22.dp)
              ) {
                Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset", tint = CyanNeon, modifier = Modifier.size(16.dp))
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Amplitude Slider
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Swell Amplitude (A)", style = MaterialTheme.typography.labelSmall, color = Color.White)
            Text("${String.format(Locale.US, "%.1f", amplitudeMeters)} m (Height: ${String.format(Locale.US, "%.1f", amplitudeMeters * 2)}m)", style = MaterialTheme.typography.labelSmall, color = CyanNeon)
          }
          Slider(
            value = amplitudeMeters,
            onValueChange = { amplitudeMeters = it },
            valueRange = 0.2f..10.0f,
            colors = SliderDefaults.colors(thumbColor = CyanNeon, activeTrackColor = CyanNeon, inactiveTrackColor = OceanCardBorder),
            modifier = Modifier.testTag("slider_swell_amplitude")
          )

          // Frequency Slider
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Swell Frequency (f)", style = MaterialTheme.typography.labelSmall, color = Color.White)
            Text("${String.format(Locale.US, "%.3f", frequencyHz)} Hz (Period: ${String.format(Locale.US, "%.1f", periodSec)}s)", style = MaterialTheme.typography.labelSmall, color = SovereignGold)
          }
          Slider(
            value = frequencyHz,
            onValueChange = { frequencyHz = it },
            valueRange = 0.04f..0.22f,
            colors = SliderDefaults.colors(thumbColor = SovereignGold, activeTrackColor = SovereignGold, inactiveTrackColor = OceanCardBorder),
            modifier = Modifier.testTag("slider_swell_frequency")
          )

          // Secondary Interference Swell & Stokes Toggle Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Switch(
                checked = enableSecondarySwell,
                onCheckedChange = { enableSecondarySwell = it },
                colors = SwitchDefaults.colors(checkedThumbColor = CyanNeon, checkedTrackColor = CyanNeon.copy(alpha = 0.3f)),
                modifier = Modifier.testTag("toggle_secondary_swell")
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Secondary Cross Swell", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              Switch(
                checked = enableStokesPeaking,
                onCheckedChange = { enableStokesPeaking = it },
                colors = SwitchDefaults.colors(checkedThumbColor = SovereignGold, checkedTrackColor = SovereignGold.copy(alpha = 0.3f))
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Stokes Non-Linear Peaking", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
          }

          if (enableSecondarySwell) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Cross Swell Amp: ${String.format(Locale.US, "%.1f", secondaryAmplitudeMeters)}m @ ${String.format(Locale.US, "%.2f", secondaryFrequencyHz)}Hz", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Slider(
              value = secondaryAmplitudeMeters,
              onValueChange = { secondaryAmplitudeMeters = it },
              valueRange = 0.2f..6.0f,
              colors = SliderDefaults.colors(thumbColor = Color(0xFF38BDF8), activeTrackColor = Color(0xFF38BDF8))
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawSwellPhysics(
  timeSec: Float,
  amplitudeM: Float,
  frequencyHz: Float,
  wavelengthM: Float,
  depthM: Float,
  enableSecondary: Boolean,
  secAmpM: Float,
  secFreqHz: Float,
  enableStokes: Boolean,
  isBreaking: Boolean
) {
  val width = size.width
  val height = size.height

  // Base Waterline level (Center of canvas)
  val baseWaterY = height * 0.48f
  val seabedY = height * 0.86f

  // Graphical scaling: map meters to pixels
  // Let 1 meter = pxPerMeter
  val pxPerMeter = (height * 0.05f).coerceIn(12f, 28f)
  val ampPx = amplitudeM * pxPerMeter
  val secAmpPx = secAmpM * pxPerMeter

  // Angular frequencies and wavenumbers
  val omega1 = 2f * PI.toFloat() * frequencyHz
  val k1 = (2f * PI.toFloat()) / (wavelengthM * (width / 500f)).coerceAtLeast(10f)

  val omega2 = 2f * PI.toFloat() * secFreqHz
  val k2 = k1 * 1.35f

  // 1. Draw Background Grid & Depth Water Column
  drawRect(
    brush = Brush.verticalGradient(
      colors = listOf(Color(0xFF030A14), Color(0xFF071B33), Color(0xFF020710)),
      startY = 0f,
      endY = height
    )
  )

  // 2. Draw Zero-crossing Equipotential Waterline (Dashed reference line)
  drawLine(
    color = Color(0xFF334155).copy(alpha = 0.6f),
    start = Offset(0f, baseWaterY),
    end = Offset(width, baseWaterY),
    strokeWidth = 1.5f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
  )

  // 3. Draw Amplitude Peak & Trough Guideline Bounds (+A and -A)
  val peakY = baseWaterY - ampPx
  val troughY = baseWaterY + ampPx

  drawLine(
    color = CyanNeon.copy(alpha = 0.35f),
    start = Offset(0f, peakY),
    end = Offset(width, peakY),
    strokeWidth = 1f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
  )
  drawLine(
    color = CyanNeon.copy(alpha = 0.35f),
    start = Offset(0f, troughY),
    end = Offset(width, troughY),
    strokeWidth = 1f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
  )

  // 4. Compute Wave Profile Surface Mesh Points (200 sample segments)
  val samples = 220
  val dx = width / samples
  val surfacePath = Path()
  val fillPath = Path()

  var firstX = 0f
  var firstY = 0f

  for (i in 0..samples) {
    val x = i * dx

    // Primary Swell Harmonic: eta1 = A * cos(kx - wt)
    val phase1 = k1 * x - omega1 * timeSec
    var eta = ampPx * cos(phase1)

    // Stokes 2nd-order crest sharpening (non-linear peaking): eta += 0.5 * k * A^2 * cos(2(kx - wt))
    if (enableStokes) {
      val stokesSteepnessFactor = (ampPx * k1 * 0.35f).coerceIn(0f, 0.45f)
      eta += (ampPx * stokesSteepnessFactor) * cos(2f * phase1)
    }

    // Secondary Cross Swell (Interference): eta2 = A2 * cos(k2*x - w2*t + phi)
    if (enableSecondary) {
      val phase2 = k2 * x - omega2 * timeSec + 1.2f
      eta += secAmpPx * cos(phase2)
    }

    val y = (baseWaterY - eta).coerceIn(40f, seabedY - 10f)

    if (i == 0) {
      firstX = x
      firstY = y
      surfacePath.moveTo(x, y)
      fillPath.moveTo(x, seabedY)
      fillPath.lineTo(x, y)
    } else {
      surfacePath.lineTo(x, y)
      fillPath.lineTo(x, y)
    }
  }

  fillPath.lineTo(width, seabedY)
  fillPath.close()

  // 5. Draw Water Column Mass Volume
  drawPath(
    path = fillPath,
    brush = Brush.verticalGradient(
      colors = listOf(
        CyanNeon.copy(alpha = if (isBreaking) 0.65f else 0.50f),
        Color(0xFF0F4C75).copy(alpha = 0.85f),
        Color(0xFF030D1A)
      ),
      startY = baseWaterY - ampPx,
      endY = seabedY
    )
  )

  // 6. Draw Glowing Surface Wave Outline
  drawPath(
    path = surfacePath,
    brush = Brush.horizontalGradient(
      colors = if (isBreaking) {
        listOf(CoralAlert, Color(0xFFFF9E00), CoralAlert)
      } else {
        listOf(CyanNeon, Color(0xFFE2F9FF), CyanNeon)
      }
    ),
    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
  )

  // 7. Subsurface Airy Orbital Tracer Particles
  // Water particles rotate in circles at the surface and decay exponentially with depth
  val tracerCols = 8
  val tracerRows = 4
  for (r in 0 until tracerRows) {
    val depthNorm = (r + 0.6f) / tracerRows.toFloat()
    val yCenter = baseWaterY + depthNorm * (seabedY - baseWaterY)
    val decay = exp((-k1 * (yCenter - baseWaterY) * 0.6f).toDouble()).toFloat()

    val orbitRadiusX = ampPx * decay
    val orbitRadiusY = ampPx * decay * (1f - depthNorm * 0.45f) // flattens near bottom

    for (c in 0 until tracerCols) {
      val xCenter = (c + 0.5f) * (width / tracerCols)
      val phase = k1 * xCenter - omega1 * timeSec

      // Draw dashed orbit trajectory ellipse
      drawOval(
        color = Color(0xFF1E3A5F).copy(alpha = 0.4f),
        topLeft = Offset(xCenter - orbitRadiusX, yCenter - orbitRadiusY),
        size = androidx.compose.ui.geometry.Size(orbitRadiusX * 2f, orbitRadiusY * 2f),
        style = Stroke(width = 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f))
      )

      // Active orbital water particle position
      val px = xCenter - orbitRadiusX * sin(phase)
      val py = yCenter - orbitRadiusY * cos(phase)

      drawCircle(
        color = if (r == 0) CyanNeon else SovereignGold.copy(alpha = 0.75f),
        radius = (3.5f - r * 0.5f).coerceAtLeast(1.5f),
        center = Offset(px, py)
      )
    }
  }

  // 8. Wavelength Measurement Bracket (λ dimension line)
  val crestX1 = (width * 0.25f)
  val crestX2 = (crestX1 + (2f * PI.toFloat() / k1)).coerceAtMost(width - 20f)
  if (crestX2 > crestX1 + 40f) {
    val bracketY = baseWaterY - ampPx - 26f

    // Dimension horizontal arrow
    drawLine(
      color = SovereignGold,
      start = Offset(crestX1, bracketY),
      end = Offset(crestX2, bracketY),
      strokeWidth = 2f
    )
    // Dimension end ticks
    drawLine(color = SovereignGold, start = Offset(crestX1, bracketY - 6f), end = Offset(crestX1, bracketY + 6f), strokeWidth = 2f)
    drawLine(color = SovereignGold, start = Offset(crestX2, bracketY - 6f), end = Offset(crestX2, bracketY + 6f), strokeWidth = 2f)
  }

  // 9. Seabed Bathymetric Shelf Line
  drawRect(
    color = Color(0xFF03070E),
    topLeft = Offset(0f, seabedY),
    size = androidx.compose.ui.geometry.Size(width, height - seabedY)
  )
  drawLine(
    color = Color(0xFF224B7A),
    start = Offset(0f, seabedY),
    end = Offset(width, seabedY),
    strokeWidth = 3f
  )
}

@Composable
private fun PhysicsMetricChip(
  label: String,
  value: String,
  color: Color,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(OceanCard.copy(alpha = 0.88f))
      .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 9.sp
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        fontFamily = SpaceGrotesk,
        maxLines = 1
      )
    }
  }
}
