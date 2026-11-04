package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MarineApiResponse(
  @Json(name = "latitude") val latitude: Double? = null,
  @Json(name = "longitude") val longitude: Double? = null,
  @Json(name = "current") val current: MarineCurrentData? = null,
  @Json(name = "hourly") val hourly: MarineHourlyData? = null
)

@JsonClass(generateAdapter = true)
data class MarineCurrentData(
  @Json(name = "time") val time: String? = null,
  @Json(name = "wave_height") val waveHeight: Float? = null,
  @Json(name = "wave_direction") val waveDirection: Float? = null,
  @Json(name = "wave_period") val wavePeriod: Float? = null,
  @Json(name = "swell_wave_height") val swellWaveHeight: Float? = null,
  @Json(name = "swell_wave_direction") val swellWaveDirection: Float? = null,
  @Json(name = "swell_wave_period") val swellWavePeriod: Float? = null,
  @Json(name = "wind_wave_height") val windWaveHeight: Float? = null
)

@JsonClass(generateAdapter = true)
data class MarineHourlyData(
  @Json(name = "time") val time: List<String>? = null,
  @Json(name = "wave_height") val waveHeight: List<Float?>? = null,
  @Json(name = "swell_wave_height") val swellWaveHeight: List<Float?>? = null,
  @Json(name = "wave_period") val wavePeriod: List<Float?>? = null
)

@JsonClass(generateAdapter = true)
data class WeatherApiResponse(
  @Json(name = "latitude") val latitude: Double? = null,
  @Json(name = "longitude") val longitude: Double? = null,
  @Json(name = "current") val current: WeatherCurrentData? = null
)

@JsonClass(generateAdapter = true)
data class WeatherCurrentData(
  @Json(name = "time") val time: String? = null,
  @Json(name = "wind_speed_10m") val windSpeedKmH: Float? = null,
  @Json(name = "wind_direction_10m") val windDirectionDeg: Float? = null,
  @Json(name = "wind_gusts_10m") val windGustsKmH: Float? = null
)

data class HourlySwellPoint(
  val timeLabel: String,
  val heightMeters: Float,
  val periodSec: Float
)

data class LiveSpotTelemetry(
  val spotId: String,
  val spotName: String,
  val timestamp: String,
  val waveHeightMeters: Float,
  val swellHeightMeters: Float,
  val swellPeriodSec: Float,
  val swellDirectionDeg: Float,
  val windSpeedKnots: Float,
  val windDirectionDeg: Float,
  val windGustsKnots: Float,
  val isOffshore: Boolean,
  val liveConditionScore: Int,
  val hourlyForecast: List<HourlySwellPoint> = emptyList(),
  val isLiveNetworkData: Boolean = true,
  val statusMessage: String = "Live Buoy & Marine Feed Active"
)
