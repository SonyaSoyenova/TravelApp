package com.example.travelapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.LinearLayout
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.travelapp.data.AppDatabase
import com.example.travelapp.data.Favorite
import com.example.travelapp.data.Session
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

class ActivityRouteMap : AppCompatActivity() {

    private lateinit var map: MapView

    private data class Stop(val point: GeoPoint, val title: Int, val description: Int, val button: Int)

    companion object {
        // Название маршрута, под которым он сохраняется в избранное
        const val ROUTE_NAME = "Маршрут по Пхукету"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Configuration.getInstance().apply {
            userAgentValue = "TravelApp/1.0 (+https://github.com/Vlada-art/TravelApp)"
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(osmdroidBasePath, "tiles").apply { mkdirs() }
        }
        setContentView(R.layout.activity_route_map)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupPaneSizes(savedInstanceState?.getBoolean("largeMap") == true)
        map = findViewById(R.id.routeMap)
        setupMap()
        findViewById<View>(R.id.mapCredit).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright")))
        }

        setupBottomNav()

        // Кнопка «Сохранить маршрут»: записывает маршрут в избранное (Create)
        findViewById<View>(R.id.btnSaveRoute).setOnClickListener {
            val userId = Session.userId(this)
            if (userId == -1L) {
                Toast.makeText(this, "Войдите в аккаунт, чтобы сохранить маршрут", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val dao = AppDatabase.get(this@ActivityRouteMap).favoriteDao()
                if (dao.isFavorite(userId, ROUTE_NAME) > 0) {
                    Toast.makeText(this@ActivityRouteMap, "Этот маршрут уже сохранён", Toast.LENGTH_SHORT).show()
                } else {
                    dao.insert(Favorite(userId = userId, placeType = "route", placeName = ROUTE_NAME))
                    Toast.makeText(this@ActivityRouteMap, "Маршрут сохранён в избранное", Toast.LENGTH_SHORT).show()
                    // Открываем «Сохранённые» сразу на вкладке «Маршруты»
                    val intent = Intent(this@ActivityRouteMap, ActivitySaved::class.java)
                    intent.putExtra("filter", "route")
                    startActivity(intent)
                }
            }
        }
    }

    private var largeMap = false

    private fun setupPaneSizes(restoredLargeMap: Boolean) {
        val handle = findViewById<View>(R.id.dragHandle)
        val mapPane = findViewById<View>(R.id.mapPane)
        val schedule = findViewById<View>(R.id.bottomSheet)
        fun resize(enlargeMap: Boolean) {
            largeMap = enlargeMap
            val mapWeight = if (largeMap) 0.65f else 0.35f
            (mapPane.layoutParams as LinearLayout.LayoutParams).apply {
                weight = mapWeight
                mapPane.layoutParams = this
            }
            (schedule.layoutParams as LinearLayout.LayoutParams).apply {
                weight = 1f - mapWeight
                schedule.layoutParams = this
            }
        }
        if (restoredLargeMap) resize(true)
        handle.setOnClickListener { resize(!largeMap) }
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var downY = 0f
        handle.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> downY = event.rawY
                MotionEvent.ACTION_UP -> {
                    val distance = event.rawY - downY
                    if (kotlin.math.abs(distance) <= touchSlop) view.performClick()
                    else resize(distance > 0)
                }
            }
            true
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("largeMap", largeMap)
    }

    private fun setupMap() {
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        val stops = listOf(
            Stop(GeoPoint(7.8277, 98.3128), R.string.place_1, R.string.place_1_desc, R.id.openStop1),
            Stop(GeoPoint(7.8467, 98.3369), R.string.place_2, R.string.place_2_desc, R.id.openStop2),
            Stop(GeoPoint(7.7974, 98.3021), R.string.place_3, R.string.place_3_desc, R.id.openStop3),
            Stop(GeoPoint(7.7621, 98.3065), R.string.place_4, R.string.place_4_desc, R.id.openStop4)
        )
        for (stop in stops) {
            val marker = Marker(map).apply {
                position = stop.point
                title = getString(stop.title)
                snippet = getString(stop.description)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    showStop(stop)
                    true
                }
            }
            map.overlays.add(marker)
            findViewById<View>(stop.button).setOnClickListener {
                map.controller.setZoom(15.0)
                map.controller.setCenter(stop.point)
                showStop(stop)
            }
        }
        map.doOnLayout {
            val padding = (44 * resources.displayMetrics.density).toInt()
            map.zoomToBoundingBox(BoundingBox.fromGeoPoints(stops.map { it.point }), false, padding)
        }
    }

    private fun showStop(stop: Stop) {
        AlertDialog.Builder(this)
            .setTitle(stop.title)
            .setMessage(stop.description)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        map.onPause()
        super.onPause()
    }
}
