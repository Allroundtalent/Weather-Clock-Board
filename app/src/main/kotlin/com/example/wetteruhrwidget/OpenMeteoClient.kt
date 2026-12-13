package com.example.wetteruhrwidget
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
data class WeatherSnapshot(val tempC: Double, val weatherCode: Int, val city: String?)
object OpenMeteoClient {
  suspend fun fetch(lat: Double, lon: Double, city: String? = null) = withContext(Dispatchers.IO) {
    runCatching {
      val u = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
      val raw = (URL(u).openConnection() as HttpURLConnection).run { connectTimeout = 5000; readTimeout = 5000; inputStream.bufferedReader().use { it.readText() }.also { disconnect() } }
      val c = JSONObject(raw).optJSONObject("current") ?: return@runCatching null
      WeatherSnapshot(c.getDouble("temperature_2m"), c.optInt("weather_code", 0), city)
    }.getOrNull()
  }
}
