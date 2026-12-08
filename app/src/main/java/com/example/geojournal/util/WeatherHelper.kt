package com.example.geojournal.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

// This object gets the weather for a place from the Open-Meteo website.
// Weather data by Open-Meteo.com
object WeatherHelper {

    // Returns text like "Clear sky, 14°C".
    // Returns null if anything goes wrong (no internet, slow answer, bad data).
    suspend fun getWeather(latitude: Double, longitude: Double): String? {

        // withContext(Dispatchers.IO) runs this in the background,
        // because internet work must not run on the main thread
        return withContext(Dispatchers.IO) {
            try {
                // The numbers are rounded to 2 decimals, which is about 1 km.
                // This protects privacy because the exact place is not sent.
                val lat = "%.2f".format(Locale.US, latitude)
                val lon = "%.2f".format(Locale.US, longitude)

                // https only, so the data is encrypted on the way
                val link = "https://api.open-meteo.com/v1/forecast" +
                        "?latitude=" + lat +
                        "&longitude=" + lon +
                        "&current=temperature_2m,weather_code"

                val connection = URL(link).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 8000
                connection.readTimeout = 8000

                // 200 means everything is fine
                if (connection.responseCode != 200) {
                    connection.disconnect()
                    return@withContext null
                }

                val text = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                // the answer looks like {"current": {"temperature_2m": 14.2, "weather_code": 3}}
                val current = JSONObject(text).getJSONObject("current")
                val temperature = current.getDouble("temperature_2m")
                val code = current.getInt("weather_code")

                describe(code) + ", " + temperature.roundToInt() + "°C"
            } catch (e: Exception) {
                null
            }
        }
    }

    // Open-Meteo sends a number for the weather. This changes it into words.
    private fun describe(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1 -> "Mainly clear"
            2 -> "Partly cloudy"
            3 -> "Cloudy"
            45, 48 -> "Fog"
            in 51..57 -> "Drizzle"
            in 61..67 -> "Rain"
            in 71..77 -> "Snow"
            in 80..82 -> "Rain showers"
            85, 86 -> "Snow showers"
            in 95..99 -> "Thunderstorm"
            else -> "Unknown weather"
        }
    }
}