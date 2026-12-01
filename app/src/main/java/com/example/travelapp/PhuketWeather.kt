package com.example.travelapp

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal data class PhuketWeather(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val wind: Double,
    val condition: String,
    val time: String
) {
    companion object {
        fun load(): PhuketWeather {
            val endpoint = "https://api.open-meteo.com/v1/forecast?latitude=7.88&longitude=98.39" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,wind_speed_10m,weather_code" +
                "&timezone=Asia%2FBangkok"
            val connection = URL(endpoint).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("Open-Meteo HTTP ${connection.responseCode}")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val current = JSONObject(body).getJSONObject("current")
                return PhuketWeather(
                    current.getDouble("temperature_2m"),
                    current.getDouble("apparent_temperature"),
                    current.getInt("relative_humidity_2m"),
                    current.getDouble("wind_speed_10m"),
                    condition(current.getInt("weather_code")),
                    current.getString("time").replace('T', ' ')
                )
            } finally {
                connection.disconnect()
            }
        }

        private fun condition(code: Int) = when (code) {
            0 -> "Ясно"
            1 -> "Преимущественно ясно"
            2 -> "Переменная облачность"
            3 -> "Пасмурно"
            45, 48 -> "Туман"
            51, 53, 55, 56, 57 -> "Морось"
            61, 63, 65, 66, 67 -> "Дождь"
            71, 73, 75, 77 -> "Снег"
            80, 81, 82 -> "Ливень"
            85, 86 -> "Снежные заряды"
            95, 96, 99 -> "Гроза"
            else -> "Код погоды WMO $code"
        }
    }
}
