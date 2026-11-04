package com.example.network

import com.example.model.WavePhysics
import com.example.model.WaveSpot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

interface OpenMeteoMarineApi {
  @GET("v1/marine")
  suspend fun getMarineConditions(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "wave_height,wave_direction,wave_period,swell_wave_height,swell_wave_direction,swell_wave_period,wind_wave_height",
    @Query("hourly") hourly: String = "wave_height,swell_wave_height,wave_period",
    @Query("timezone") timezone: String = "auto"
  ): MarineApiResponse
}

interface OpenMeteoWeatherApi {
  @GET("v1/forecast")
  suspend fun getWeatherConditions(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "wind_speed_10m,wind_direction_10m,wind_gusts_10m",
    @Query("timezone") timezone: String = "auto"
  ): WeatherApiResponse
}

class MarineWeatherClient {
  private val moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .addInterceptor(HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    })
    .build()

  private val marineRetrofit = Retrofit.Builder()
    .baseUrl("https://marine-api.open-meteo.com/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

  private val weatherRetrofit = Retrofit.Builder()
    .baseUrl("https://api.open-meteo.com/")
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .build()

  val marineService: OpenMeteoMarineApi = marineRetrofit.create(OpenMeteoMarineApi::class.java)
  val weatherService: OpenMeteoWeatherApi = weatherRetrofit.create(OpenMeteoWeatherApi::class.java)

  suspend fun fetchLiveTelemetry(spot: WaveSpot): Result<LiveSpotTelemetry> = withContext(Dispatchers.IO) {
    try {
      coroutineScope {
        val marineDeferred = async {
          marineService.getMarineConditions(spot.latitude, spot.longitude)
        }
        val weatherDeferred = async {
          weatherService.getWeatherConditions(spot.latitude, spot.longitude)
        }

        val marineData = marineDeferred.await()
        val weatherData = weatherDeferred.await()

        val curMarine = marineData.current
        val curWeather = weatherData.current

        val waveHeight = curMarine?.waveHeight ?: curMarine?.swellWaveHeight ?: spot.defaultHeightMeters
        val swellHeight = curMarine?.swellWaveHeight ?: waveHeight
        val swellPeriod = curMarine?.swellWavePeriod ?: curMarine?.wavePeriod ?: spot.defaultPeriodSec
        val swellDirection = curMarine?.swellWaveDirection ?: curMarine?.waveDirection ?: spot.idealSwellDirectionDeg

        // Convert km/h to knots (1 km/h ≈ 0.539957 knots)
        val windSpeedKnots = (curWeather?.windSpeedKmH ?: 15f) * 0.539957f
        val windGustsKnots = (curWeather?.windGustsKmH ?: 22f) * 0.539957f
        val windDirection = curWeather?.windDirectionDeg ?: spot.idealWindDirectionDeg

        val isOffshore = WavePhysics.isOffshoreWind(swellDirection, windDirection)

        // Calculate live condition score against spot ideal parameters
        val swellDiff = kotlin.math.abs((spot.idealSwellDirectionDeg - swellDirection + 360f) % 360f)
        val swellScore = (1f - (swellDiff / 180f)).coerceIn(0f, 1f) * 45f
        val windScore = if (isOffshore) 35f else 10f
        val heightScore = ((waveHeight / spot.defaultHeightMeters).coerceIn(0.2f, 1.8f) / 1.8f) * 20f
        val conditionScore = (swellScore + windScore + heightScore).toInt().coerceIn(20, 99)

        // Parse hourly forecast points (up to 12 hours)
        val hourlyPoints = mutableListOf<HourlySwellPoint>()
        val hourlyTimes = marineData.hourly?.time ?: emptyList()
        val hourlyHeights = marineData.hourly?.swellWaveHeight ?: marineData.hourly?.waveHeight ?: emptyList()
        val hourlyPeriods = marineData.hourly?.wavePeriod ?: emptyList()

        for (i in 0 until minOf(hourlyTimes.size, hourlyHeights.size, 12)) {
          val timeStr = hourlyTimes[i]
          val h = hourlyHeights[i] ?: waveHeight
          val p = hourlyPeriods.getOrNull(i) ?: swellPeriod
          val formattedHour = if (timeStr.contains("T")) {
            timeStr.substringAfter("T").take(5)
          } else {
            "${i * 2}:00"
          }
          hourlyPoints.add(HourlySwellPoint(timeLabel = formattedHour, heightMeters = h, periodSec = p))
        }

        val currentTimeFormatted = SimpleDateFormat("HH:mm", Locale.US).format(Date())

        Result.success(
          LiveSpotTelemetry(
            spotId = spot.id,
            spotName = spot.name,
            timestamp = "Today $currentTimeFormatted Local",
            waveHeightMeters = waveHeight,
            swellHeightMeters = swellHeight,
            swellPeriodSec = swellPeriod,
            swellDirectionDeg = swellDirection,
            windSpeedKnots = windSpeedKnots,
            windDirectionDeg = windDirection,
            windGustsKnots = windGustsKnots,
            isOffshore = isOffshore,
            liveConditionScore = conditionScore,
            hourlyForecast = hourlyPoints,
            isLiveNetworkData = true,
            statusMessage = "Connected to Open-Meteo Marine Telemetry"
          )
        )
      }
    } catch (e: Exception) {
      // Fallback telemetry if network call fails or device is temporarily offline
      val isOffshore = WavePhysics.isOffshoreWind(spot.idealSwellDirectionDeg, spot.idealWindDirectionDeg)
      val fallback = LiveSpotTelemetry(
        spotId = spot.id,
        spotName = spot.name,
        timestamp = "Cached Baseline",
        waveHeightMeters = spot.defaultHeightMeters,
        swellHeightMeters = spot.defaultHeightMeters * 0.9f,
        swellPeriodSec = spot.defaultPeriodSec,
        swellDirectionDeg = spot.idealSwellDirectionDeg,
        windSpeedKnots = 10f,
        windDirectionDeg = spot.idealWindDirectionDeg,
        windGustsKnots = 14f,
        isOffshore = isOffshore,
        liveConditionScore = 85,
        hourlyForecast = listOf(
          HourlySwellPoint("06:00", spot.defaultHeightMeters * 0.85f, spot.defaultPeriodSec),
          HourlySwellPoint("09:00", spot.defaultHeightMeters * 0.95f, spot.defaultPeriodSec),
          HourlySwellPoint("12:00", spot.defaultHeightMeters, spot.defaultPeriodSec),
          HourlySwellPoint("15:00", spot.defaultHeightMeters * 1.05f, spot.defaultPeriodSec),
          HourlySwellPoint("18:00", spot.defaultHeightMeters * 0.98f, spot.defaultPeriodSec)
        ),
        isLiveNetworkData = false,
        statusMessage = "Offline Baseline Telemetry: ${e.localizedMessage ?: "No connection"}"
      )
      Result.success(fallback)
    }
  }
}
