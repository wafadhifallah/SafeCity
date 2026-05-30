package com.example.safecity.repository

import androidx.lifecycle.LiveData
import com.example.safecity.data.Incident
import com.example.safecity.data.IncidentDao

class IncidentRepository(private val dao: IncidentDao) {

    val allIncidents: LiveData<List<Incident>> = dao.getAllIncidents()

    fun getByCategory(cat: String) = dao.getByCategory(cat)

    fun getMyIncidents(uid: String) = dao.getMyIncidents(uid)

    suspend fun insert(incident: Incident) = dao.insert(incident)

    suspend fun delete(incident: Incident) = dao.delete(incident)

    suspend fun countMyIncidents(uid: String) = dao.countMyIncidents(uid)
}