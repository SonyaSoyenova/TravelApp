package com.example.travelapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import java.io.IOException
import java.text.NumberFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException

class ActivityCityPhuket : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_city_phuket)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<Button>(R.id.refreshWeather).setOnClickListener { refreshWeather() }
        refreshWeather()
        setupBack()
        setupBottomNav()
        goTo(R.id.chipHotels, ActivityHotels::class.java)
        goTo(R.id.chipBeaches, ActivityBeaches::class.java)
        goTo(R.id.chipRestaurants, ActivityRestaurants::class.java)
        goTo(R.id.chipEntertainment, ActivityEntertainment::class.java)
        setupFavoriteHearts()
    }

    private fun refreshWeather() {
        val refresh = findViewById<Button>(R.id.refreshWeather)
        val status = findViewById<TextView>(R.id.weatherStatus)
        val source = findViewById<TextView>(R.id.weatherSource)
        refresh.isEnabled = false
        status.setText(R.string.weather_loading)
        source.setText(R.string.weather_source)
        for (id in listOf(R.id.temperature, R.id.feelsLike, R.id.humidity, R.id.wind)) {
            findViewById<TextView>(id).setText(R.string.weather_empty)
        }
        lifecycleScope.launch {
            try {
                val weather = withContext(Dispatchers.IO) { PhuketWeather.load() }
                val numbers = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }
                findViewById<TextView>(R.id.temperature).text = "${numbers.format(weather.temperature)} °C"
                findViewById<TextView>(R.id.feelsLike).text = "${numbers.format(weather.feelsLike)} °C"
                findViewById<TextView>(R.id.humidity).text = "${weather.humidity} %"
                findViewById<TextView>(R.id.wind).text = "${numbers.format(weather.wind)} км/ч"
                status.text = weather.condition
                source.text = getString(R.string.weather_time, weather.time)
            } catch (e: IOException) {
                status.setText(R.string.weather_error)
            } catch (e: JSONException) {
                status.setText(R.string.weather_error)
            } finally {
                refresh.isEnabled = true
            }
        }
    }
}
