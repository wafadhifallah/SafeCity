package com.example.safecity.data

import androidx.room.Entity
import androidx.room.PrimaryKey
 bjhmhhhh,,,,,,
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val password: String,
    val role: String  // "ADMIN" ou "USER"
)