package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BreakerType
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.SovereignGold

@Composable
fun BreakerDiagram(
  type: BreakerType,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(OceanCard)
      .border(1.dp, OceanCardBorder, RoundedCornerShape(14.dp))
      .padding(14.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = type.label,
            style = MaterialTheme.typography.titleMedium,
            color = CyanNeon
          )
          Text(
            text = "Iribarren Criteria: ${type.iribarrenRange}",
            style = MaterialTheme.typography.labelSmall,
            color = SovereignGold
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(90.dp)
      ) {
        val w = size.width
        val h = size.height

        // Draw seabed slope
        val seabedPath = Path().apply {
          moveTo(0f, h - 8f)
          when (type) {
            BreakerType.SPILLING -> {
              // Gentle slope
              lineTo(w * 0.7f, h - 22f)
              lineTo(w, h - 35f)
            }
            BreakerType.PLUNGING -> {
              // Moderate steep shelf
              lineTo(w * 0.45f, h - 15f)
              lineTo(w * 0.65f, h - 50f)
              lineTo(w, h - 55f)
            }
            BreakerType.COLLAPSING -> {
              // Very steep abrupt ledge
              lineTo(w * 0.50f, h - 12f)
              lineTo(w * 0.70f, h - 68f)
              lineTo(w, h - 70f)
            }
            BreakerType.SURGING -> {
              // Near-vertical sea wall / cliff
              lineTo(w * 0.55f, h - 10f)
              lineTo(w * 0.75f, h - 82f)
              lineTo(w, h - 84f)
            }
          }
        }

        drawPath(
          path = seabedPath,
          color = Color(0xFF64748B),
          style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )

        // Draw water surface profile
        val waterPath = Path().apply {
          moveTo(0f, h * 0.45f)
          when (type) {
            BreakerType.SPILLING -> {
              cubicTo(w * 0.35f, h * 0.42f, w * 0.55f, h * 0.22f, w * 0.68f, h * 0.22f)
              // Foam sliding down front
              lineTo(w * 0.78f, h * 0.40f)
              lineTo(w, h * 0.42f)
            }
            BreakerType.PLUNGING -> {
              cubicTo(w * 0.30f, h * 0.42f, w * 0.50f, h * 0.12f, w * 0.60f, h * 0.12f)
              // Overhanging lip loop
              cubicTo(w * 0.72f, h * 0.12f, w * 0.75f, h * 0.38f, w * 0.65f, h * 0.44f)
              lineTo(w, h * 0.46f)
            }
            BreakerType.COLLAPSING -> {
              cubicTo(w * 0.35f, h * 0.42f, w * 0.58f, h * 0.18f, w * 0.68f, h * 0.18f)
              lineTo(w * 0.74f, h * 0.32f)
              lineTo(w, h * 0.35f)
            }
            BreakerType.SURGING -> {
              // Swell riding straight up the bank
              cubicTo(w * 0.40f, h * 0.42f, w * 0.65f, h * 0.28f, w * 0.82f, h * 0.22f)
              lineTo(w, h * 0.22f)
            }
          }
        }

        drawPath(
          path = waterPath,
          color = CyanNeon,
          style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = type.description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp
      )
    }
  }
}
