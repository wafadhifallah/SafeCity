package com.example.safecity.ui
import com.example.safecity.utils.PrefsManager
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.example.safecity.R
import com.example.safecity.databinding.ActivityMainBinding
import com.example.safecity.network.RetrofitClient
import com.example.safecity.viewmodel.IncidentViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: IncidentViewModel
    private lateinit var map: MapView
    private var myLocationOverlay: MyLocationNewOverlay? = null
    private var currentLat = 36.8065  // Tunis par défaut
    private var currentLon = 10.1815

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Configuration OSM obligatoire
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osm_prefs", Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = packageName

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IncidentViewModel::class.java]

        setupMap()
        setupNavigation()
        requestLocationPermission()
    }

    private fun setupMap() {
        map = binding.map
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // Position par défaut : Tunis
        val startPoint = GeoPoint(currentLat, currentLon)
        map.controller.setZoom(14.0)
        map.controller.setCenter(startPoint)

        // Observer les incidents et placer les marqueurs
        viewModel.allIncidents.observe(this) { incidents ->
            map.overlays.removeAll(
                map.overlays.filterIsInstance<Marker>()
            )
            incidents.forEach { incident ->
                val marker = Marker(map)
                marker.position = GeoPoint(incident.latitude, incident.longitude)
                marker.title = incident.title
                marker.snippet = incident.category

                // Icône selon catégorie
                val icon = when (incident.category) {
                    "Accident"   -> R.drawable.ic_marker_red
                    "Feu"        -> R.drawable.ic_marker_orange
                    "Vol"        -> R.drawable.ic_marker_purple
                    "Inondation" -> R.drawable.ic_marker_blue
                    else         -> R.drawable.ic_marker_green
                }
                marker.icon = getDrawable(icon)
                map.overlays.add(marker)
            }
            map.invalidate()
        }
    }

    private fun setupNavigation() {
        val prefs = PrefsManager(this)

        // ✅ FAB toujours visible pour tout le monde
        binding.fab.show()

        binding.fab.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_map -> true
                R.id.nav_list -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                R.id.nav_logout -> {
                    prefs.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1)
        } else {
            enableMyLocation()
        }
    }

    private fun enableMyLocation() {
        myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this), map)
        myLocationOverlay!!.enableMyLocation()

        myLocationOverlay!!.runOnFirstFix {
            val myLocation = myLocationOverlay!!.myLocation
            if (myLocation != null) {
                currentLat = myLocation.latitude
                currentLon = myLocation.longitude
                runOnUiThread {
                    // ✅ Zoom plus précis — niveau 18 au lieu de 15
                    map.controller.animateTo(myLocation)
                    map.controller.setZoom(18.0)
                    loadWeather(currentLat, currentLon)
                }
            }
        }
        map.overlays.add(myLocationOverlay)

        // ✅ Aussi utiliser LocationManager pour position immédiate
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {

            // Essayer GPS d'abord, puis réseau
            val gpsLocation = locationManager.getLastKnownLocation(
                android.location.LocationManager.GPS_PROVIDER)
            val netLocation = locationManager.getLastKnownLocation(
                android.location.LocationManager.NETWORK_PROVIDER)

            val best = when {
                gpsLocation != null -> gpsLocation
                netLocation != null -> netLocation
                else -> null
            }

            best?.let {
                currentLat = it.latitude
                currentLon = it.longitude
                val point = GeoPoint(it.latitude, it.longitude)
                map.controller.animateTo(point)
                map.controller.setZoom(18.0)
                loadWeather(it.latitude, it.longitude)
            }
        }

        loadWeather(currentLat, currentLon)
    }

    private fun loadWeather(lat: Double, lon: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val weather = RetrofitClient.weatherApi.getWeather(
                    lat, lon, RetrofitClient.WEATHER_API_KEY
                )
                withContext(Dispatchers.Main) {
                    val temp = weather.main.temp.toInt()
                    val desc = weather.weather[0].description
                    val humidity = weather.main.humidity
                    binding.tvWeather.text = "🌡 $temp°C  $desc  💧$humidity%"
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.tvWeather.text = "Météo indisponible"
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            Toast.makeText(this, "GPS refusé — position par défaut utilisée", Toast.LENGTH_SHORT).show()
            loadWeather(currentLat, currentLon)
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
        myLocationOverlay?.enableMyLocation()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
        myLocationOverlay?.disableMyLocation()
    }

    override fun onDestroy() {
        super.onDestroy()
        map.onDetach()
    }
}