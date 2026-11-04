package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WaveSpotRepository
import com.example.model.BathymetryType
import com.example.model.BreakerType
import com.example.model.FluidDynamicsEngine
import com.example.model.SimulationParams
import com.example.model.WavePhysics
import com.example.navigation.Screen
import com.example.network.MarineWeatherClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("WaveSovereign", appName)
  }

  @Test
  fun `test wave physics calculations`() {
    val period = 14f
    val celerity = WavePhysics.calculateDeepWaterCelerity(period)
    assertTrue("Celerity should be positive", celerity > 20f)

    val power = WavePhysics.calculateWaveEnergyFluxKW(3f, period)
    assertTrue("Power should be positive", power > 50f)

    val iribarren = WavePhysics.calculateIribarrenNumber(3f, period, BathymetryType.SHALLOW_REEF_SLAB)
    val breaker = WavePhysics.classifyBreaker(iribarren)
    assertNotNull(breaker)
  }

  @Test
  fun `test hash router navigation mapping`() {
    assertEquals(Screen.WAVE_SIM, Screen.fromHash("#/sim"))
    assertEquals(Screen.SPOT_ATLAS, Screen.fromHash("#/spots"))
    assertEquals(Screen.SOVEREIGN_LIBRARY, Screen.fromHash("#/library"))
    assertEquals(Screen.OCEAN_RADIO, Screen.fromHash("#/radio"))
    assertEquals(Screen.HYDRO_LAB, Screen.fromHash("#/lab"))
  }

  @Test
  fun `test fluid dynamics engine perturbation and propagation`() {
    val engine = FluidDynamicsEngine(columnCount = 100)
    assertEquals(100, engine.columns.size)

    engine.perturb(0.5f, -25f, 0.05f)
    assertTrue("Center column should have non-zero velocity", engine.columns[50].velocity != 0f)

    for (step in 0 until 10) {
      engine.update(1.0f)
    }

    assertTrue("Neighbor column 49 should receive propagated wave energy", engine.columns[49].height != 0f)
    assertTrue("Neighbor column 51 should receive propagated wave energy", engine.columns[51].height != 0f)

    engine.triggerTsunamiPulse()
    assertTrue("Column 0 should have elevated height after tsunami pulse", engine.columns[0].height > 50f)
  }

  @Test
  fun `test marine weather telemetry client`() = runBlocking {
    val client = MarineWeatherClient()
    val spotRepo = WaveSpotRepository()
    val pipeline = spotRepo.getSpotById("pipeline")
    assertNotNull(pipeline)

    val result = client.fetchLiveTelemetry(pipeline!!)
    assertTrue("Telemetry fetch result should be successful", result.isSuccess)
    val telemetry = result.getOrNull()
    assertNotNull(telemetry)
    assertTrue("Wave height must be positive", telemetry!!.waveHeightMeters > 0f)
    assertTrue("Swell period must be positive", telemetry.swellPeriodSec > 0f)
  }

  @Test
  fun `test wwdws radio modes and broadcast titles`() {
    val modes = com.example.model.SoundscapeMode.entries
    assertTrue("Should have multiple WWDWS soundscape modes", modes.size >= 5)
    modes.forEach { mode ->
      assertEquals("WWDWS", mode.callsign)
      assertTrue("Should contain WWDWS in full broadcast title", mode.fullBroadcastTitle.startsWith("WWDWS"))
      assertTrue("Base frequency should be positive", mode.baseFreqHz > 0f)
    }
  }

  @Test
  fun `test swell physics harmonics parameters and dispersion`() {
    val modes = com.example.model.WaveSimViewMode.entries
    assertTrue("Should include SWELL_HARMONICS in view modes", modes.contains(com.example.model.WaveSimViewMode.SWELL_HARMONICS))

    val freq = 0.08f // 12.5s period
    val period = 1f / freq
    val wavelength = WavePhysics.calculateDeepWaterWavelength(period)
    assertTrue("Deep water wavelength should be realistic", wavelength > 100f && wavelength < 400f)

    val amplitude = 2.5f
    val height = amplitude * 2f
    val steepness = height / wavelength
    assertTrue("Steepness must be positive and below Michell limit for normal wave", steepness < 0.142f)
  }
}
