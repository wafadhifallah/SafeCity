package com.example.safecity.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.safecity.databinding.ActivityIncidentDetailBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class IncidentDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIncidentDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncidentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar avec flèche retour
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // Récupérer les données depuis l'intent
        val title       = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val category    = intent.getStringExtra("category") ?: ""
        val latitude    = intent.getDoubleExtra("latitude", 0.0)
        val longitude   = intent.getDoubleExtra("longitude", 0.0)
        val photoPath   = intent.getStringExtra("photoPath") ?: ""
        val date        = intent.getLongExtra("date", 0L)

        supportActionBar?.title = title

        // Remplir les vues
        binding.tvDetailTitle.text       = title
        binding.tvDetailCategory.text    = category
        binding.tvDetailDescription.text =
            if (description.isEmpty()) "Aucune description" else description
        binding.tvDetailCoords.text =
            "📍 ${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)}"

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        binding.tvDetailDate.text = "📅 ${sdf.format(Date(date))}"

        // Couleur selon catégorie
        val color = when (category) {
            "Accident"   -> android.graphics.Color.parseColor("#E53935")
            "Feu"        -> android.graphics.Color.parseColor("#FB8C00")
            "Vol"        -> android.graphics.Color.parseColor("#8E24AA")
            "Inondation" -> android.graphics.Color.parseColor("#1E88E5")
            else         -> android.graphics.Color.parseColor("#43A047")
        }
        binding.tvDetailCategory.setTextColor(color)

        // Afficher photo si elle existe
        if (photoPath.isNotEmpty() && File(photoPath).exists()) {
            Glide.with(this)
                .load(photoPath)
                .centerCrop()
                .into(binding.ivDetailPhoto)
        } else {
            binding.ivDetailPhoto.setImageResource(
                android.R.drawable.ic_menu_camera)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}