package com.example.safecity.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.safecity.data.Incident
import com.example.safecity.data.SafeCityDatabase
import com.example.safecity.repository.IncidentRepository
import kotlinx.coroutines.launch

class IncidentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IncidentRepository
    val allIncidents: LiveData<List<Incident>>

    init {
        val dao = SafeCityDatabase.getDatabase(application).incidentDao()
        repository = IncidentRepository(dao)
        allIncidents = repository.allIncidents
    }

    fun getByCategory(cat: String) = repository.getByCategory(cat)

    fun getMyIncidents() = repository.getMyIncidents("user1")

    fun insert(incident: Incident) = viewModelScope.launch {
        repository.insert(incident)
    }

    fun delete(incident: Incident) = viewModelScope.launch {
        repository.delete(incident)
    }

    suspend fun countMyIncidents() = repository.countMyIncidents("user1")
}