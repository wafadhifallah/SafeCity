package com.example.safecity.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.safecity.data.Incident
import com.example.safecity.databinding.ItemIncidentBinding
import com.example.safecity.ui.IncidentDetailActivity
import java.text.SimpleDateFormat
import java.util.*

class IncidentAdapter(
    private val onDelete: (Incident) -> Unit
) : ListAdapter<Incident, IncidentAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemIncidentBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(incident: Incident) {
            binding.tvTitle.text       = incident.title
            binding.tvCategory.text    = incident.category
            binding.tvDescription.text = incident.description
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            binding.tvDate.text  = sdf.format(Date(incident.date))
            binding.tvCoords.text =
                "${String.format("%.4f", incident.latitude)}, " +
                        "${String.format("%.4f", incident.longitude)}"

            val color = when (incident.category) {
                "Accident"   -> android.graphics.Color.parseColor("#E53935")
                "Feu"        -> android.graphics.Color.parseColor("#FB8C00")
                "Vol"        -> android.graphics.Color.parseColor("#8E24AA")
                "Inondation" -> android.graphics.Color.parseColor("#1E88E5")
                else         -> android.graphics.Color.parseColor("#43A047")
            }
            binding.tvCategory.setTextColor(color)

            // ✅ Clic sur la carte → ouvrir détail
            binding.root.setOnClickListener {
                val context = binding.root.context
                val intent = Intent(context, IncidentDetailActivity::class.java).apply {
                    putExtra("title",       incident.title)
                    putExtra("description", incident.description)
                    putExtra("category",    incident.category)
                    putExtra("latitude",    incident.latitude)
                    putExtra("longitude",   incident.longitude)
                    putExtra("photoPath",   incident.photoPath)
                    putExtra("date",        incident.date)
                }
                context.startActivity(intent)
            }

            binding.btnDelete.setOnClickListener { onDelete(incident) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemIncidentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Incident>() {
        override fun areItemsTheSame(a: Incident, b: Incident) = a.id == b.id
        override fun areContentsTheSame(a: Incident, b: Incident) = a == b
    }
}