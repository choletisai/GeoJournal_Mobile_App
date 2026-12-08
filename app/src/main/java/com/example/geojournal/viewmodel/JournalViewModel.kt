package com.example.geojournal.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.geojournal.data.AppDatabase
import com.example.geojournal.data.JournalRepository
import com.example.geojournal.model.JournalEntry
import com.example.geojournal.util.WeatherHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JournalRepository
    val allEntries: Flow<List<JournalEntry>>

    // ---- the "draft" is the memory that is being written right now ----
    var draftPhotoPath by mutableStateOf<String?>(null)
        private set
    var draftLatitude by mutableStateOf<Double?>(null)
        private set
    var draftLongitude by mutableStateOf<Double?>(null)
        private set
    var draftPlace by mutableStateOf<String?>(null)
        private set

    // new in Sprint 4, the weather part of the draft
    var draftWeather by mutableStateOf<String?>(null)
        private set
    var weatherLoading by mutableStateOf(false)
        private set
    var weatherFailed by mutableStateOf(false)
        private set

    init {
        val dao = AppDatabase.getDatabase(application).journalDao()
        repository = JournalRepository(dao)
        allEntries = repository.allEntries
    }

    fun setDraftPhoto(path: String) {
        draftPhotoPath?.let { File(it).delete() }
        draftPhotoPath = path
    }

    fun setDraftLocation(latitude: Double, longitude: Double, place: String) {
        draftLatitude = latitude
        draftLongitude = longitude
        draftPlace = place
    }

    // gets the weather for the given place, in the background
    fun loadWeather(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            weatherLoading = true
            weatherFailed = false

            val result = WeatherHelper.getWeather(latitude, longitude)

            if (result == null) {
                draftWeather = null
                weatherFailed = true
            } else {
                draftWeather = result
            }
            weatherLoading = false
        }
    }

    fun clearDraft(deletePhoto: Boolean) {
        if (deletePhoto) {
            draftPhotoPath?.let { File(it).delete() }
        }
        draftPhotoPath = null
        draftLatitude = null
        draftLongitude = null
        draftPlace = null
        draftWeather = null
        weatherLoading = false
        weatherFailed = false
    }

    fun addEntry(title: String, note: String) {
        // copy the draft values first, because clearDraft empties them
        val photo = draftPhotoPath
        val lat = draftLatitude
        val lon = draftLongitude
        val placeName = draftPlace
        val weatherText = draftWeather

        clearDraft(deletePhoto = false)

        viewModelScope.launch {
            val today = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val entry = JournalEntry(
                title = title,
                note = note,
                place = placeName ?: "Not added yet",
                date = today,
                weather = weatherText ?: "Not added yet",
                photoPath = photo,
                latitude = lat,
                longitude = lon
            )
            repository.addEntry(entry)
        }
    }

    suspend fun getEntryById(id: Int): JournalEntry? {
        return repository.getEntryById(id)
    }

    fun deleteEntry(entry: JournalEntry) {
        entry.photoPath?.let { File(it).delete() }

        viewModelScope.launch {
            repository.deleteEntry(entry.id)
        }
    }
}