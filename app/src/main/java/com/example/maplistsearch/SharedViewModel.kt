package com.example.maplistsearch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng

class SharedViewModel : ViewModel() {

    private val _allPlaces = generateSamplePlaces()

    private val _filteredPlaces = MutableLiveData<List<Place>>(_allPlaces)
    val filteredPlaces: LiveData<List<Place>> = _filteredPlaces

    private val _selectedPlace = MutableLiveData<Place?>()
    val selectedPlace: LiveData<Place?> = _selectedPlace

    /**
     * Filters the list of places based on a search query.
     */
    fun filter(query: String) {
        val q = query.trim().lowercase()
        _filteredPlaces.value = if (q.isEmpty()) {
            _allPlaces
        } else {
            _allPlaces.filter {
                it.name.lowercase().contains(q) || it.desc.lowercase().contains(q)
            }
        }
    }

    /**
     * Sets the currently selected place.
     */
    fun selectPlace(place: Place) {
        _selectedPlace.value = place
    }

    /**
     * Generates a sample list of places in NYC.
     */
    private fun generateSamplePlaces(): List<Place> {
        return listOf(
            Place("Central Park", "The green heart of Manhattan", 40.785091, -73.968285),
            Place("Times Square", "Bright lights and billboards", 40.758896, -73.985130),
            Place("Statue of Liberty", "A colossal neoclassical sculpture", 40.689247, -74.044502),
            Place("Empire State Building", "102-story Art Deco skyscraper", 40.748817, -73.985428),
            Place("Brooklyn Bridge", "A historic hybrid cable-stayed/suspension bridge", 40.706086, -73.996864)
        )
    }
}
