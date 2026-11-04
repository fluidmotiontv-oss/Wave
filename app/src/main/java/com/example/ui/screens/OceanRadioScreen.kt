package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.OceanAudioEngine
import com.example.audio.WwdwsRadioService
import com.example.model.SoundscapeMode
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SpaceGrotesk

@Composable
fun OceanRadioScreen(
  audioEngine: OceanAudioEngine
) {
  val context = LocalContext.current
  val isPlaying by audioEngine.isPlaying.collectAsState()
  val currentMode by audioEngine.currentMode.collectAsState()
  val volume by audioEngine.volume.collectAsState()
  val visualizerBars by audioEngine.visualizerBars.collectAsState()

  var selectedTimerMins by remember { mutableStateOf<Int?>(null) }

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

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OceanDeep)
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Header: WWDWS Branding
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "WWDWS",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontFamily = SpaceGrotesk,
            letterSpacing = 1.sp
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "RADIO",
            style = MaterialTheme.typography.titleLarge,
            color = CyanNeon,
            fontFamily = SpaceGrotesk,
            letterSpacing = 1.sp
          )
          Spacer(modifier = Modifier.width(8.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(if (isPlaying) Color(0xFF10B981).copy(alpha = onAirAlpha) else Color(0xFF475569))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = if (isPlaying) "ON AIR" else "STANDBY",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontSize = 9.sp,
              fontFamily = SpaceGrotesk
            )
          }
        }
        Text(
          text = "World-Wide Deep Wave Station • Background Streaming Active",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.Default.Radio,
        contentDescription = null,
        tint = SovereignGold,
        modifier = Modifier.size(26.dp)
      )
    }

    Spacer(modifier = Modifier.height(18.dp))

    // WWDWS Broadcast Studio Hero Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(
          Brush.verticalGradient(
            colors = listOf(OceanCard, OceanMidnight, Color(0xFF081C33))
          )
        )
        .border(1.dp, CyanNeon.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
        .padding(20.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Dial Badge
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(OceanSurface)
            .border(1.dp, SovereignGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(
            text = "${currentMode.callsign} ${currentMode.frequencyChannel}",
            style = MaterialTheme.typography.labelMedium,
            color = SovereignGold,
            fontFamily = SpaceGrotesk
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Station Channel Title & Harmonic Subtitle
        Text(
          text = currentMode.title,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontFamily = SpaceGrotesk
        )
        Text(
          text = currentMode.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Animated Frequency Spectrum Waveform Visualizer
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 8.dp)
        ) {
          val barCount = visualizerBars.size
          val spacing = 6.dp.toPx()
          val totalSpacing = spacing * (barCount - 1)
          val barWidth = (size.width - totalSpacing) / barCount

          visualizerBars.forEachIndexed { i, factor ->
            val barHeight = (size.height * factor).coerceIn(6f, size.height)
            val startX = i * (barWidth + spacing)
            val startY = (size.height - barHeight) / 2f

            drawRoundRect(
              brush = Brush.verticalGradient(
                colors = listOf(CyanNeon, SovereignGold.copy(alpha = 0.7f), Color(0xFF007791)),
                startY = startY,
                endY = startY + barHeight
              ),
              topLeft = Offset(startX, startY),
              size = Size(barWidth, barHeight),
              cornerRadius = CornerRadius(4f, 4f)
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Master Play / Pause Action Button
        IconButton(
          onClick = {
            audioEngine.togglePlay()
            if (!isPlaying) {
              WwdwsRadioService.startService(context)
            }
          },
          modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(CyanNeon)
            .testTag("toggle_play_radio")
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isPlaying) "Pause WWDWS Radio" else "Play WWDWS Radio",
            tint = OceanDeep,
            modifier = Modifier.size(38.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Background Playback Active Banner
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Headphones,
            contentDescription = null,
            tint = Color(0xFF10B981),
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Background Audio Active: Plays continuously across all screens & when device sleeps",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF10B981),
            fontSize = 11.sp
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Volume Slider
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.VolumeDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Slider(
            value = volume,
            onValueChange = { audioEngine.setVolume(it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
              thumbColor = CyanNeon,
              activeTrackColor = CyanNeon,
              inactiveTrackColor = OceanCardBorder
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("volume_slider")
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.Default.VolumeUp,
            contentDescription = null,
            tint = CyanNeon,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Sleep Timer Selector
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Timer,
          contentDescription = null,
          tint = SovereignGold,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "SLEEP TIMER",
          style = MaterialTheme.typography.labelMedium,
          color = SovereignGold,
          fontFamily = SpaceGrotesk
        )
      }
      selectedTimerMins?.let { mins ->
        Text(
          text = "$mins mins set",
          style = MaterialTheme.typography.labelSmall,
          color = CyanNeon
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      item {
        TimerChip(label = "Off", isSelected = selectedTimerMins == null) {
          selectedTimerMins = null
        }
      }
      items(listOf(15, 30, 45, 60)) { mins ->
        TimerChip(label = "${mins}m", isSelected = selectedTimerMins == mins) {
          selectedTimerMins = mins
        }
      }
    }

    Spacer(modifier = Modifier.height(22.dp))

    // WWDWS Frequency Channels List
    Text(
      text = "WWDWS BROADCAST FREQUENCY CHANNELS",
      style = MaterialTheme.typography.labelSmall,
      color = CyanNeon,
      letterSpacing = 0.5.sp,
      fontFamily = SpaceGrotesk
    )
    Spacer(modifier = Modifier.height(10.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SoundscapeMode.entries.forEach { mode ->
        val isSelected = currentMode == mode
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("soundscape_${mode.name}")
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) OceanSurface else OceanCard)
            .border(
              1.dp,
              if (isSelected) CyanNeon else OceanCardBorder,
              RoundedCornerShape(14.dp)
            )
            .clickable {
              audioEngine.setMode(mode)
              if (!isPlaying) {
                audioEngine.start()
                WwdwsRadioService.startService(context)
              }
            }
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else OceanDeep)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = mode.frequencyChannel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) CyanNeon else SovereignGold,
                    fontFamily = SpaceGrotesk
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = mode.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
              )
            }

            Text(
              text = "${mode.baseFreqHz.toInt()} Hz",
              style = MaterialTheme.typography.labelMedium,
              color = if (isSelected) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(110.dp))
  }
}

@Composable
private fun TimerChip(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(if (isSelected) SovereignGold.copy(alpha = 0.2f) else OceanCard)
      .border(1.dp, if (isSelected) SovereignGold else OceanCardBorder, RoundedCornerShape(8.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 7.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (isSelected) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}
