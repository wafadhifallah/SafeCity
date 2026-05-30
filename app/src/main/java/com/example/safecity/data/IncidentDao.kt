package com.example.safecity.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface IncidentDao {

    @Query("SELECT * FROM incidents ORDER BY date DESC")
    fun getAllIncidents(): LiveData<List<Incident>>

    @Query("SELECT * FROM incidents WHERE category = :cat ORDER BY date DESC")
    fun getByCategory(cat: String): LiveData<List<Incident>>

    @Query("SELECT * FROM incidents WHERE userId = :uid ORDER BY date DESC")
    fun getMyIncidents(uid: String): LiveData<List<Incident>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(incident: Incident)

    @Delete
    suspend fun delete(incident: Incident)

    @Query("SELECT COUNT(*) FROM incidents WHERE userId = :uid")
    suspend fun countMyIncidents(uid: String): Int
}