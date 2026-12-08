package com.stenopolz.weatherapp.network.data.onecall

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
data.feels_like Temperature. This temperature parameter accounts for the human perception of weather. Units – default: kelvin, metric: Celsius, imperial: Fahrenheit.
data.pressure Atmospheric pressure at sea level, hPa
data.humidity Humidity, %
data.dew_point Atmospheric temperature (varying according to pressure and humidity) below which water droplets begin to condense and dew can form. Units – default: kelvin, metric: Celsius, imperial: Fahrenheit
data.clouds Cloudiness, %
data.uvi Current UV index.
data.visibility Average visibility, metres. The maximum value of the visibility is 10 km
data.wind_speed Wind speed. Units – default: metre/sec, metric: metre/sec, imperial: miles/hour. How to change units used
data.wind_gust (where available) Wind gust. Units – default: metre/sec, metric: metre/sec, imperial: miles/hour. How to change units used
data.wind_deg Wind direction, degrees (meteorological)
data.rain
data.rain.1h (where available) Precipitation, mm/h. Please note that only mm/h as units of measurement are available for this parameter
data.snow
data.snow.1h (where available) Precipitation, mm/h. Please note that only mm/h as units of measurement are available for this parameter
data.weather
data.alerts
 */
@Serializable
data class WeatherDataDTO(
    @SerialName("dt")
    val datetime: Long,
    val sunrise: Long,
    val sunset: Long,
    val temp: Float,
    @SerialName("feels_like")
    val feelsLike: Float,
    val pressure: Int,
    val humidity: Int,
    @SerialName("dew_point")
    val dewPoint: Float,
    val clouds: Int,
    val uvi: Float,
    val visibility: Int,
    @SerialName("wind_speed")
    val windSpeed: Float,
    @SerialName("wind_gust")
    val windGust: Float?,
    @SerialName("wind_deg")
    val windDeg: Int,
    val rain: Float?,
    val snow: Float?,
    val weather: List<WeatherDTO>,
)
