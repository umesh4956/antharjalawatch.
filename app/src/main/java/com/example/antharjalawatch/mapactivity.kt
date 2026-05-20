package com.example.antharjalawatch

import android.location.Geocoder
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import java.io.IOException
import java.util.Locale

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private val db = FirebaseFirestore.getInstance()
    private lateinit var tvMapStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        tvMapStatus = findViewById(R.id.tvMapStatus)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        btnBack.setOnClickListener { finish() }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Default center — Bengaluru
        val defaultLocation = LatLng(12.9716, 77.5946)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
        
        mMap.uiSettings.isZoomControlsEnabled = true

        loadBorewellsFromFirebase()
    }

    private fun loadBorewellsFromFirebase() {
        tvMapStatus.text = "🔍 Searching for locations..."

        db.collection("borewells")
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    tvMapStatus.text = "No borewells added yet."
                    return@addOnSuccessListener
                }

                val geocoder = Geocoder(this, Locale.getDefault())
                var markerCount = 0

                for (doc in documents) {
                    val locationName = doc.getString("location") ?: continue
                    val owner        = doc.getString("owner")    ?: ""
                    val depth        = doc.getString("depth")    ?: "?"
                    val status       = doc.getString("status")   ?: "Active"
                    val yield        = doc.getString("yield")    ?: "?"

                    try {
                        // Attempt to get coordinates from the location name
                        val addresses = geocoder.getFromLocationName(locationName, 1)
                        if (addresses != null && addresses.isNotEmpty()) {
                            val address = addresses[0]
                            val latLng = LatLng(address.latitude, address.longitude)

                            val markerColor = when (status) {
                                "Active" -> BitmapDescriptorFactory.HUE_GREEN
                                "Low"    -> BitmapDescriptorFactory.HUE_YELLOW
                                "Dry"     -> BitmapDescriptorFactory.HUE_RED
                                else      -> BitmapDescriptorFactory.HUE_BLUE
                            }

                            val snippet = when (status) {
                                "Active" -> "🟢 Active | Depth: ${depth}ft | Yield: ${yield} in/hr" +
                                        if (owner.isNotEmpty()) " | Owner: $owner" else ""
                                "Low"    -> "🟡 Low Yield | Depth: ${depth}ft | Yield: ${yield} in/hr" +
                                        if (owner.isNotEmpty()) " | Owner: $owner" else ""
                                "Dry"    -> "🔴 Dry | Depth: ${depth}ft" +
                                        if (owner.isNotEmpty()) " | Owner: $owner" else ""
                                else     -> "Depth: ${depth}ft"
                            }

                            mMap.addMarker(
                                MarkerOptions()
                                    .position(latLng)
                                    .title("📍 $locationName")
                                    .snippet(snippet)
                                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
                            )
                            markerCount++
                            
                            // Zoom to the first marker found
                            if (markerCount == 1) {
                                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 12f))
                            }
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }

                tvMapStatus.text = "🗺 Found $markerCount location(s) on map"
            }
            .addOnFailureListener {
                tvMapStatus.text = "❌ Error loading data."
            }
    }
}