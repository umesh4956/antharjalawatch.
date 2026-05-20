package com.example.antharjalawatch

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private var borewellCount = 0
    private var activeCount   = 0
    private val db = FirebaseFirestore.getInstance()

    private val addBorewellLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data     = result.data
                val location = data?.getStringExtra("location") ?: "Unknown"
                val owner    = data?.getStringExtra("owner")    ?: ""
                val depth    = data?.getStringExtra("depth")    ?: "?"
                val year     = data?.getStringExtra("year")     ?: "?"
                val yield    = data?.getStringExtra("yield")    ?: "?"
                val status   = data?.getStringExtra("status")   ?: "Active"
                val notes    = data?.getStringExtra("notes")    ?: ""

                val borewell = hashMapOf(
                    "location"  to location,
                    "owner"     to owner,
                    "depth"     to depth,
                    "year"      to year,
                    "yield"     to yield,
                    "status"    to status,
                    "notes"     to notes,
                    "timestamp" to System.currentTimeMillis()
                )

                db.collection("borewells")
                    .add(borewell)
                    .addOnSuccessListener {
                        Toast.makeText(this, "✅ Borewell saved to cloud!", Toast.LENGTH_SHORT).show()
                        loadCountFromFirebase()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "❌ Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    }

                borewellCount++
                if (status == "Active") activeCount++
                val tvCount  = findViewById<TextView>(R.id.tvBorewellCount)
                val tvActive = findViewById<TextView>(R.id.tvActiveCount)
                val tvNoData = findViewById<TextView>(R.id.tvNoData)
                tvCount.text  = borewellCount.toString()
                tvActive.text = activeCount.toString()
                val statusEmoji = when (status) {
                    "Active" -> "🟢"; "Low" -> "🟡"; "Dry" -> "🔴"; else -> "⚪"
                }
                val ownerText = if (owner.isNotEmpty()) " | Owner: $owner" else ""
                tvNoData.text = "Last Added: $location$ownerText\n" +
                        "Depth: ${depth}ft | Yield: ${yield} in/hr | $statusEmoji $status"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnAdd      = findViewById<Button>(R.id.btnAdd)
        val btnView     = findViewById<Button>(R.id.btnView)
        val btnAlerts   = findViewById<Button>(R.id.btnAlerts)
        val btnMap      = findViewById<Button>(R.id.btnMap)
        val btnRecharge = findViewById<Button>(R.id.btnRecharge)

        loadCountFromFirebase()

        btnAdd.setOnClickListener {
            addBorewellLauncher.launch(Intent(this, AddBorewellActivity::class.java))
        }

        btnView.setOnClickListener {
            startActivity(Intent(this, ViewRecordsActivity::class.java))
        }

        btnAlerts.setOnClickListener {
            startActivity(Intent(this, AlertsActivity::class.java))
        }

        btnMap.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }

        btnRecharge.setOnClickListener {
            startActivity(Intent(this, RechargeGuideActivity::class.java))
        }
    }

    private fun loadCountFromFirebase() {
        val tvCount  = findViewById<TextView>(R.id.tvBorewellCount)
        val tvActive = findViewById<TextView>(R.id.tvActiveCount)
        val tvNoData = findViewById<TextView>(R.id.tvNoData)
        db.collection("borewells").get()
            .addOnSuccessListener { documents ->
                borewellCount = documents.size()
                activeCount   = documents.count { it.getString("status") == "Active" }
                tvCount.text  = borewellCount.toString()
                tvActive.text = activeCount.toString()
                if (borewellCount > 0) {
                    tvNoData.text = "$borewellCount borewell(s) loaded from cloud ☁️"
                }
            }
            .addOnFailureListener {
                tvNoData.text = "Could not load data. Check internet."
            }
    }
}