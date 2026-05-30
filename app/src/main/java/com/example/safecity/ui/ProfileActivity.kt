package com.example.safecity.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.safecity.adapter.IncidentAdapter
import com.example.safecity.databinding.ActivityProfileBinding
import com.example.safecity.viewmodel.IncidentViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var viewModel: IncidentViewModel
    private lateinit var adapter: IncidentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Toolbar avec flèche retour
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        viewModel = ViewModelProvider(this)[IncidentViewModel::class.java]

        adapter = IncidentAdapter { incident ->
            viewModel.delete(incident)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        viewModel.getMyIncidents().observe(this) { incidents ->
            adapter.submitList(incidents)
            binding.tvCount.text = "${incidents.size} signalement(s)"
        }

        // Filtres par catégorie
        binding.chipAll.setOnClickListener {
            viewModel.allIncidents.observe(this) { adapter.submitList(it) }
        }
        binding.chipAccident.setOnClickListener {
            viewModel.getByCategory("Accident").observe(this) { adapter.submitList(it) }
        }
        binding.chipFeu.setOnClickListener {
            viewModel.getByCategory("Feu").observe(this) { adapter.submitList(it) }
        }
        binding.chipVol.setOnClickListener {
            viewModel.getByCategory("Vol").observe(this) { adapter.submitList(it) }
        }
    }

    // ✅ Flèche retour
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true

    }
}

