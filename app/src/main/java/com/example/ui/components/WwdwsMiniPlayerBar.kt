package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.audio.OceanAudioEngine
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SpaceGrotesk

@Composable
fun WwdwsMiniPlayerBar(
  audioEngine: OceanAudioEngine,
  onOpenRadioStudio: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isPlaying by audioEngine.isPlaying.collectAsState()
  val currentMode by audioEngine.currentMode.collectAsState()
  val visualizerBars by audioEngine.visualizerBars.collectAsState()

  val infiniteTransition = rememberInfiniteTransition(label = "OnAirPulse")
  val onAirAlpha by infiniteTransition.animateFloat(
    initialValue = 0.4f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "OnAirPulseAlpha"
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 4.dp)
      .testTag("wwdws_mini_player_bar")
      .clip(RoundedCornerShape(16.dp))
      .background(
        Brush.horizontalGradient(
          colors = listOf(OceanMidnight, OceanCard, Color(0xFF0C2442))
        )
      )
      .border(1.dp, CyanNeon.copy(alpha = if (isPlaying) 0.7f else 0.3f), RoundedCornerShape(16.dp))
      .clickable(onClick = onOpenRadioStudio)
      .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Left: WWDWS Branding & On-Air Badge
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (isPlaying) CyanNeon.copy(alpha = 0.2f) else OceanDeep)
            .border(1.dp, if (isPlaying) CyanNeon else Color(0xFF334155), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Radio,
            contentDescription = "WWDWS Radio",
            tint = if (isPlaying) CyanNeon else SovereignGold,
            modifier = Modifier.size(18.dp)
          )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "WWDWS ${currentMode.frequencyChannel}",
              style = MaterialTheme.typography.labelSmall,
              color = CyanNeon,
              fontFamily = SpaceGrotesk,
              letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (isPlaying) Color(0xFF10B981).copy(alpha = onAirAlpha) else Color(0xFF475569))
                .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
              Text(
                text = if (isPlaying) "ON AIR" else "STANDBY",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontSize = 8.sp,
                fontFamily = SpaceGrotesk
              )
            }
          }

          Text(
            text = "${currentMode.title} (${currentMode.baseFreqHz.toInt()} Hz)",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            maxLines = 1
          )
        }
      }

      // Middle: Real-time Mini Equalizer Spectrum (6 bars)
      if (isPlaying) {
        Canvas(
          modifier = Modifier
            .width(36.dp)
            .height(20.dp)
            .padding(horizontal = 4.dp)
        ) {
          val barCount = 6
          val spacing = 2.dp.toPx()
          val barWidth = (size.width - spacing * (barCount - 1)) / barCount
          for (b in 0 until barCount) {
            val factor = visualizerBars.getOrElse(b * 2) { 0.2f }
            val barH = (size.height * factor).coerceIn(4f, size.height)
            val x = b * (barWidth + spacing)
            val y = size.height - barH
            drawRoundRect(
              color = CyanNeon,
              topLeft = Offset(x, y),
              size = Size(barWidth, barH),
              cornerRadius = CornerRadius(2f, 2f)
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
      }

      // Right: Play / Pause Button
      IconButton(
        onClick = { audioEngine.togglePlay() },
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(CyanNeon)
          .testTag("wwdws_mini_play_pause")
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (isPlaying) "Pause WWDWS Radio" else "Play WWDWS Radio",
          tint = OceanDeep,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}
