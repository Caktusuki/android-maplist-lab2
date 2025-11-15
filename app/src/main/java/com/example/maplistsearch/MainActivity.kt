package com.example.maplistsearch

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.maplistsearch.databinding.ActivityMainBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private lateinit var vm: SharedViewModel
    private var map: GoogleMap? = null
    private val markers = mutableMapOf<String, Marker>()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            enableMyLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm = ViewModelProvider(this).get(SharedViewModel::class.java)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map_container) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupSearchView()
        setupBottomSheet()
        observeViewModel()
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                vm.filter(query ?: "")
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                vm.filter(newText ?: "")
                return true
            }
        })
    }

    private fun setupBottomSheet() {
        val bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheetContainer)
        bottomSheetBehavior.peekHeight = 400 // Set initial peek height
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    private fun observeViewModel() {
        vm.filteredPlaces.observe(this) { places ->
            updateMapMarkers(places)
        }

        vm.selectedPlace.observe(this) { place ->
            place?.let {
                val latLng = LatLng(it.lat, it.lng)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                markers[it.name]?.showInfoWindow()
                BottomSheetBehavior.from(binding.bottomSheetContainer).state = BottomSheetBehavior.STATE_COLLAPSED
            }
        }
    }

    private fun updateMapMarkers(places: List<Place>) {
        map?.clear()
        markers.clear()
        places.forEach { place ->
            val latLng = LatLng(place.lat, place.lng)
            val marker = map?.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title(place.name)
                    .snippet(place.desc)
            )
            if (marker != null) {
                markers[place.name] = marker
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        enableMyLocation()

        // Set initial camera position
        val nyc = LatLng(40.7128, -74.0060)
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(nyc, 11f))
    }

    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            map?.isMyLocationEnabled = true
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
}
