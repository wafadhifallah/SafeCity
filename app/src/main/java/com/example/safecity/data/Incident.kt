package com.example.safecity.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,       // "Accident", "Feu", "Vol", "Inondation", "Autre"
    val latitude: Double,
    val longitude: Double,
    val photoPath: String = "", // chemin vers la photo
    val date: Long = System.currentTimeMillis(),
    val userId: String = "user1"
)