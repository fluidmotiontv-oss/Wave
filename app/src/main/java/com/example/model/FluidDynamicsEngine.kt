package com.example.model

import java.util.Random
import kotlin.math.PI
import kotlin.math.cosh
import kotlin.math.sin
import kotlin.math.sinh

data class FluidSplashParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var radius: Float,
  var alpha: Float = 1.0f,
  var life: Float = 1.0f
)

data class OrbitalTracer(
  val originX: Float,
  val originY: Float,
  val depthRatio: Float, // 0 = surface, 1 = seabed
  var currentX: Float = originX,
  var currentY: Float = originY
)

class FluidColumn(
  var height: Float = 0f,
  var velocity: Float = 0f
)

enum class FluidViscosity(val label: String, val damping: Float, val tension: Float, val spread: Float) {
  SEAWATER("Ocean Seawater", 0.005f, 0.028f, 0.28f),
  LIGHT_FRESHWATER("Fresh Water", 0.003f, 0.032f, 0.32f),
  HIGH_SALINITY_BRINE("Dense Brine (Deep Trench)", 0.012f, 0.022f, 0.22f),
  TURBULENT_FOAM("White-Water Aerated", 0.020f, 0.015f, 0.18f)
}

enum class WaveSimViewMode(val title: String, val iconName: String) {
  OCEAN_BARREL("Plunging Barrel 3D", "Barrel"),
  SWELL_HARMONICS("Swell Physics (Amp/Freq)", "Harmonics"),
  FLUID_WAVE_TANK("Interactive Fluid Basin", "Wave Tank"),
  ORBITAL_PHYSICS("Orbital Particle Field", "Particle Flow")
}

class FluidDynamicsEngine(val columnCount: Int = 100) {
  val columns = Array(columnCount) { FluidColumn() }
  private val leftDeltas = FloatArray(columnCount)
  private val rightDeltas = FloatArray(columnCount)

  val particles = mutableListOf<FluidSplashParticle>()
  val tracers = mutableListOf<OrbitalTracer>()
  private val random = Random()

  var viscosity: FluidViscosity = FluidViscosity.SEAWATER
  var obstaclePositionIndex: Int? = null // Column index of reef obstacle
  var hasSolitaryPulse: Boolean = false

  fun initializeTracers(width: Float, surfaceY: Float, bedY: Float) {
    tracers.clear()
    val rows = 4
    val cols = 8
    for (r in 0 until rows) {
      val depthRatio = (r + 0.5f) / rows.toFloat()
      val y = surfaceY + depthRatio * (bedY - surfaceY)
      for (c in 0 until cols) {
        val x = (c + 0.5f) * (width / cols)
        tracers.add(OrbitalTracer(originX = x, originY = y, depthRatio = depthRatio))
      }
    }
  }

  fun perturb(normalizedX: Float, velocityY: Float, radiusNormalized: Float = 0.05f) {
    val centerIndex = (normalizedX * (columnCount - 1)).toInt().coerceIn(0, columnCount - 1)
    val radiusCount = ((radiusNormalized * columnCount).toInt()).coerceAtLeast(1)

    for (i in -radiusCount..radiusCount) {
      val idx = centerIndex + i
      if (idx in 0 until columnCount) {
        val dist = kotlin.math.abs(i).toFloat() / radiusCount
        val factor = 1f - (dist * dist)
        columns[idx].velocity += velocityY * factor * 0.4f
        columns[idx].height += velocityY * factor * 0.25f

        // Launch water splash droplets if upward velocity is high
        if (velocityY < -15f && random.nextFloat() < 0.4f) {
          particles.add(
            FluidSplashParticle(
              x = (idx.toFloat() / (columnCount - 1)),
              y = 0f,
              vx = (random.nextFloat() * 2f - 1f) * 0.006f,
              vy = (velocityY * 0.008f) - (random.nextFloat() * 0.02f),
              radius = 2.5f + random.nextFloat() * 3.5f
            )
          )
        }
      }
    }
  }

  fun triggerTsunamiPulse() {
    for (i in 0..12) {
      if (i < columnCount) {
        columns[i].height += 65f * (1f - i / 12f)
        columns[i].velocity += 12f
      }
    }
  }

  fun toggleReefObstacle() {
    obstaclePositionIndex = if (obstaclePositionIndex == null) (columnCount * 0.55f).toInt() else null
  }

  fun update(timeStep: Float = 1.0f) {
    val tension = viscosity.tension
    val damping = viscosity.damping
    val spread = viscosity.spread

    // 1. Spring-mass acceleration update
    for (i in 0 until columnCount) {
      // If obstacle is present at this index, constrain movement (reef absorption/reflection)
      if (i == obstaclePositionIndex) {
        columns[i].height *= 0.85f
        columns[i].velocity *= 0.5f
        continue
      }
      val col = columns[i]
      val force = -tension * col.height - damping * col.velocity
      col.velocity += force * timeStep
      col.height += col.velocity * timeStep
    }

    // 2. Wave propagation neighbor spread (Euler diffusion pass)
    val passes = 8
    for (pass in 0 until passes) {
      for (i in 0 until columnCount) {
        if (i > 0) {
          leftDeltas[i] = spread * (columns[i].height - columns[i - 1].height)
          columns[i - 1].velocity += leftDeltas[i]
        }
        if (i < columnCount - 1) {
          rightDeltas[i] = spread * (columns[i].height - columns[i + 1].height)
          columns[i + 1].velocity += rightDeltas[i]
        }
      }
      for (i in 0 until columnCount) {
        if (i > 0) columns[i - 1].height += leftDeltas[i]
        if (i < columnCount - 1) columns[i + 1].height += rightDeltas[i]
      }
    }

    // 3. Update splash particles
    val particleIterator = particles.iterator()
    while (particleIterator.hasNext()) {
      val p = particleIterator.next()
      p.x += p.vx
      p.y += p.vy
      p.vy += 0.0018f // gravity pulling drop back down
      p.life -= 0.025f
      p.alpha = p.life.coerceIn(0f, 1f)
      if (p.life <= 0f) {
        particleIterator.remove()
      }
    }
  }

  fun updateTracers(waveHeight: Float, period: Float, time: Float) {
    val k = 2f * PI.toFloat() / 200f // wave number
    val omega = 2f * PI.toFloat() / period.coerceAtLeast(4f)
    val d = 160f // nominal water depth

    for (t in tracers) {
      val depth = t.depthRatio * d
      val zPlusD = (d - depth).coerceAtLeast(0.1f)

      // Airy wave particle kinematics
      val horizRadius = (waveHeight * 12f * (cosh(k * zPlusD) / sinh(k * d))).toFloat().coerceIn(2f, 38f)
      val vertRadius = (waveHeight * 12f * (sinh(k * zPlusD) / sinh(k * d))).toFloat().coerceIn(1f, 38f)

      val phase = k * t.originX - omega * time
      t.currentX = t.originX - horizRadius * sin(phase)
      t.currentY = t.originY + vertRadius * kotlin.math.cos(phase)
    }
  }
}
