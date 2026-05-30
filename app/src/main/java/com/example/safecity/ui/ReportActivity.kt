package com.example.safecity.ui

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import com.example.safecity.data.Incident
import com.example.safecity.databinding.ActivityReportBinding
import com.example.safecity.viewmodel.IncidentViewModel
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding
    private lateinit var viewModel: IncidentViewModel
    private var currentLat = 0.0
    private var currentLon = 0.0
    private var photoPath = ""
    private var photoUri: Uri? = null
    private val CAMERA_REQUEST = 100
    private val LOCATION_REQUEST = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Toolbar avec flèche retour
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        viewModel = ViewModelProvider(this)[IncidentViewModel::class.java]

        // Spinner catégories
        val categories = arrayOf("Accident", "Feu", "Vol", "Inondation", "Autre")
        val adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        // GPS auto
        getLocation()

        binding.btnPhoto.setOnClickListener { takePhoto() }
        binding.btnSubmit.setOnClickListener { submitIncident() }
    }

    private fun getLocation() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_REQUEST)
            return
        }

        try {
            val locationManager =
                getSystemService(Context.LOCATION_SERVICE) as LocationManager

            // Essayer getLastKnownLocation d'abord
            val gpsLocation = locationManager
                .getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val netLocation = locationManager
                .getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            val best = gpsLocation ?: netLocation

            if (best != null) {
                // Position trouvée immédiatement
                currentLat = best.latitude
                currentLon = best.longitude
                binding.tvLocation.text =
                    "📍 ${String.format("%.4f", best.latitude)}, " +
                            "${String.format("%.4f", best.longitude)}"
            } else {
                binding.tvLocation.text = "📍 Recherche GPS..."

                // LocationListener COMPLET — toutes les méthodes
                val locationListener = object : android.location.LocationListener {
                    override fun onLocationChanged(
                        loc: android.location.Location) {
                        currentLat = loc.latitude
                        currentLon = loc.longitude
                        runOnUiThread {
                            binding.tvLocation.text =
                                "📍 ${String.format("%.4f", loc.latitude)}, " +
                                        "${String.format("%.4f", loc.longitude)}"
                        }
                        locationManager.removeUpdates(this)
                    }


                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(
                        provider: String?,
                        status: Int,
                        extras: android.os.Bundle?) {}
                }

                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    0L, 0f,
                    locationListener
                )
            }
        } catch (e: Exception) {
            binding.tvLocation.text = "GPS indisponible"
            currentLat = 36.8065
            currentLon = 10.1815
        }
    }

    private fun takePhoto() {
        // lancer et Vérifier permission caméra
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.CAMERA), CAMERA_REQUEST)
            return
        }

        try {
            val timeStamp = SimpleDateFormat(
                "yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir =
                getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            // Créer le fichier photo
            val photoFile = File.createTempFile(
                "INCIDENT_${timeStamp}_", ".jpg", storageDir)
            photoPath = photoFile.absolutePath
            photoUri = FileProvider.getUriForFile(
                this, "${packageName}.fileprovider", photoFile)
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            startActivityForResult(intent, CAMERA_REQUEST)
        } catch (e: Exception) {
            Toast.makeText(this,
                "Erreur caméra : ${e.message}",
                Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated in Java")
    // Lancer l'app caméra
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CAMERA_REQUEST && resultCode == RESULT_OK) {
            binding.ivPhoto.setImageURI(photoUri)
            binding.tvPhotoStatus.text = "✅ Photo prise"
        }
    }

    private fun submitIncident() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()

        if (title.isEmpty()) {
            binding.etTitle.error = "Titre requis"
            return
        }

        // Si pas de GPS position Tunis par défaut
        if (currentLat == 0.0) {
            currentLat = 36.8065
            currentLon = 10.1815
        }

        val incident = Incident(
            title = title,
            description = description,
            category = category,
            latitude = currentLat,
            longitude = currentLon,
            photoPath = photoPath
        )

        viewModel.insert(incident)

        // Notification à l'ajout
        sendIncidentNotification(category)

        Toast.makeText(this,
            "Incident signalé !", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun sendIncidentNotification(category: String) {
        try {
            val channelId = "safecity_channel"
            val manager =
                getSystemService(Context.NOTIFICATION_SERVICE)
                        as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId, "SafeCity",
                    NotificationManager.IMPORTANCE_DEFAULT)
                manager.createNotificationChannel(channel)
            }

            val notif = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Incident signalé !")
                .setContentText("$category signalé avec succès")
                .setAutoCancel(true)
                .build()

            manager.notify(System.currentTimeMillis().toInt(), notif)
        } catch (e: Exception) {
            // Silencieux si notification échoue
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_REQUEST -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    getLocation()
                } else {
                    binding.tvLocation.text = "GPS refusé"
                    currentLat = 36.8065
                    currentLon = 10.1815
                }
            }
            CAMERA_REQUEST -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takePhoto()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}