package com.example.antharjalawatch

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ViewRecordsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_records)

        val recyclerView    = findViewById<RecyclerView>(R.id.recyclerView)
        val tvRecordCount   = findViewById<TextView>(R.id.tvRecordCount)
        val tvEmptyState    = findViewById<TextView>(R.id.tvEmptyState)
        val tvSummaryActive = findViewById<TextView>(R.id.tvSummaryActive)
        val tvSummaryLow    = findViewById<TextView>(R.id.tvSummaryLow)
        val tvSummaryDry    = findViewById<TextView>(R.id.tvSummaryDry)
        val btnBack         = findViewById<Button>(R.id.btnBack)

        // Show loading state
        tvRecordCount.text = "Loading from cloud..."
        tvEmptyState.visibility  = View.GONE
        recyclerView.visibility  = View.GONE

        // Load all borewells from Firebase
        db.collection("borewells")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->

                val borewellList = mutableListOf<Borewell>()

                for (doc in documents) {
                    borewellList.add(
                        Borewell(
                            location = doc.getString("location") ?: "",
                            owner    = doc.getString("owner")    ?: "",
                            depth    = doc.getString("depth")    ?: "",
                            year     = doc.getString("year")     ?: "",
                            yield    = doc.getString("yield")    ?: "",
                            status   = doc.getString("status")   ?: "Active",
                            notes    = doc.getString("notes")    ?: ""
                        )
                    )
                }

                // Update UI
                tvRecordCount.text = "${borewellList.size} borewell(s) logged"

                if (borewellList.isEmpty()) {
                    recyclerView.visibility = View.GONE
                    tvEmptyState.visibility = View.VISIBLE
                } else {
                    recyclerView.visibility = View.VISIBLE
                    tvEmptyState.visibility = View.GONE
                }

                // Summary counts
                val activeCount = borewellList.count { it.status == "Active" }
                val lowCount    = borewellList.count { it.status == "Low" }
                val dryCount    = borewellList.count { it.status == "Dry" }
                tvSummaryActive.text = "🟢 Active: $activeCount"
                tvSummaryLow.text    = "🟡 Low: $lowCount"
                tvSummaryDry.text    = "🔴 Dry: $dryCount"

                // Setup RecyclerView
                recyclerView.layoutManager = LinearLayoutManager(this)
                recyclerView.adapter       = BorewellAdapter(borewellList)
            }
            .addOnFailureListener {
                tvRecordCount.text      = "Failed to load data"
                tvEmptyState.text       = "Could not connect to cloud.\nCheck your internet connection."
                tvEmptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
