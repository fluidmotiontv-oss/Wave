package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.SovereignGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CompassRose(
  swellDeg: Float,
  windDeg: Float,
  modifier: Modifier = Modifier
) {
  Box(modifier = modifier.size(64.dp)) {
    Canvas(modifier = Modifier.size(64.dp)) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val radius = (size.width / 2f) - 6f

      // Compass Outer Ring
      drawCircle(
        color = Color(0xFF224B7A),
        center = center,
        radius = radius,
        style = Stroke(width = 1.5f)
      )

      // Cardinal N, S, E, W markers
      val cardinalOffsets = listOf(
        Offset(center.x, center.y - radius + 3f),
        Offset(center.x, center.y + radius - 3f),
        Offset(center.x + radius - 3f, center.y),
        Offset(center.x - radius + 3f, center.y)
      )
      cardinalOffsets.forEach { pos ->
        drawCircle(color = Color(0xFF64748B), radius = 1.5f, center = pos)
      }

      // Swell Direction Vector (Cyan) - vector pointing in incoming swell direction
      val swellRad = (swellDeg - 90f) * (PI.toFloat() / 180f)
      val swellArrowHead = Offset(
        center.x + radius * 0.82f * cos(swellRad),
        center.y + radius * 0.82f * sin(swellRad)
      )
      drawLine(
        color = CyanNeon,
        start = center,
        end = swellArrowHead,
        strokeWidth = 3f,
        cap = StrokeCap.Round
      )
      drawCircle(color = CyanNeon, radius = 3.5f, center = swellArrowHead)

      // Wind Direction Vector (Gold)
      val windRad = (windDeg - 90f) * (PI.toFloat() / 180f)
      val windArrowHead = Offset(
        center.x + radius * 0.70f * cos(windRad),
        center.y + radius * 0.70f * sin(windRad)
      )
      drawLine(
        color = SovereignGold,
        start = center,
        end = windArrowHead,
        strokeWidth = 2.5f,
        cap = StrokeCap.Round
      )
      drawCircle(color = SovereignGold, radius = 2.5f, center = windArrowHead)
    }
  }
}
