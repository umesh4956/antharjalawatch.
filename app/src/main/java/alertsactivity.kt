package com.example.antharjalawatch

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class AlertsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alerts)

        val tvStatus        = findViewById<TextView>(R.id.tvAlertStatus)
        val tvAvgDepth      = findViewById<TextView>(R.id.tvAvgDepth)
        val tvTotalWells    = findViewById<TextView>(R.id.tvTotalWells)
        val tvActiveWells   = findViewById<TextView>(R.id.tvActiveWells)
        val tvDryWells      = findViewById<TextView>(R.id.tvDryWells)
        val tvLowWells      = findViewById<TextView>(R.id.tvLowWells)
        val tvAlertMessage  = findViewById<TextView>(R.id.tvAlertMessage)
        val tvAdvice        = findViewById<TextView>(R.id.tvAdvice)
        val cardAlert       = findViewById<LinearLayout>(R.id.cardAlert)
        val btnBack         = findViewById<Button>(R.id.btnBack)
        val tvLoading       = findViewById<TextView>(R.id.tvLoading)

        // Show loading
        tvLoading.visibility = View.VISIBLE
        cardAlert.visibility = View.GONE

        // Load data from Firebase
        db.collection("borewells")
            .get()
            .addOnSuccessListener { documents ->

                tvLoading.visibility = View.GONE
                cardAlert.visibility = View.VISIBLE

                if (documents.isEmpty) {
                    tvStatus.text      = "⚠️ No Data Yet"
                    tvAlertMessage.text = "Add borewells first to see water stress alerts."
                    tvAdvice.text      = "Go back and add borewell records."
                    cardAlert.setBackgroundColor(0xFFE3F2FD.toInt())
                    tvStatus.setTextColor(0xFF1565C0.toInt())
                    return@addOnSuccessListener
                }

                // Calculate stats
                val total   = documents.size()
                val active  = documents.count { it.getString("status") == "Active" }
                val dry     = documents.count { it.getString("status") == "Dry" }
                val low     = documents.count { it.getString("status") == "Low" }

                // Calculate average depth
                var totalDepth = 0.0
                var depthCount = 0
                for (doc in documents) {
                    val depth = doc.getString("depth")?.toDoubleOrNull()
                    if (depth != null) {
                        totalDepth += depth
                        depthCount++
                    }
                }
                val avgDepth = if (depthCount > 0) totalDepth / depthCount else 0.0

                // Update stats UI
                tvTotalWells.text  = "💧 Total Borewells: $total"
                tvActiveWells.text = "🟢 Active: $active"
                tvLowWells.text    = "🟡 Low Yield: $low"
                tvDryWells.text    = "🔴 Dry: $dry"
                tvAvgDepth.text    = "📏 Avg Depth: ${"%.1f".format(avgDepth)} ft"

                // Calculate stress level
                val dryPercent = if (total > 0) (dry.toDouble() / total) * 100 else 0.0
                val lowPercent = if (total > 0) (low.toDouble() / total) * 100 else 0.0

                // Determine alert level
                when {
                    dryPercent >= 50 -> {
                        // Critical
                        cardAlert.setBackgroundColor(0xFFFFEBEE.toInt())
                        tvStatus.text       = "🔴 CRITICAL — Severe Water Stress"
                        tvStatus.setTextColor(0xFFC62828.toInt())
                        tvAlertMessage.text = "More than 50% of borewells in your area are DRY. " +
                                "The water table has dropped significantly. Immediate action required!"
                        tvAdvice.text       = "✋ Stop digging new borewells\n" +
                                "💧 Start borewell recharge immediately\n" +
                                "🚰 Reduce daily water usage\n" +
                                "📢 Alert your community"
                    }
                    dryPercent >= 25 || lowPercent >= 50 -> {
                        // Warning
                        cardAlert.setBackgroundColor(0xFFFFF8E1.toInt())
                        tvStatus.text       = "🟡 WARNING — Moderate Water Stress"
                        tvStatus.setTextColor(0xFFF57F17.toInt())
                        tvAlertMessage.text = "Several borewells are dry or showing low yield. " +
                                "Water table is declining in your area. Take preventive action."
                        tvAdvice.text       = "⚠️ Limit non-essential water use\n" +
                                "💧 Consider borewell recharge structures\n" +
                                "📊 Monitor borewell levels weekly\n" +
                                "🌧️ Harvest rainwater where possible"
                    }
                    dryPercent > 0 || lowPercent > 0 -> {
                        // Caution
                        cardAlert.setBackgroundColor(0xFFFFF3E0.toInt())
                        tvStatus.text       = "🟠 CAUTION — Early Warning Signs"
                        tvStatus.setTextColor(0xFFE65100.toInt())
                        tvAlertMessage.text = "Some borewells are showing reduced yield. " +
                                "Monitor closely and take early precautions."
                        tvAdvice.text       = "👀 Monitor borewell levels regularly\n" +
                                "💡 Use water efficiently\n" +
                                "🌱 Plan recharge structures proactively"
                    }
                    else -> {
                        // All good
                        cardAlert.setBackgroundColor(0xFFE8F5E9.toInt())
                        tvStatus.text       = "🟢 GOOD — Water Table is Healthy"
                        tvStatus.setTextColor(0xFF2E7D32.toInt())
                        tvAlertMessage.text = "All borewells in your area are active and showing " +
                                "good yield. Water table is in a healthy state. Keep monitoring!"
                        tvAdvice.text       = "✅ Continue regular monitoring\n" +
                                "💧 Maintain current water usage\n" +
                                "🌿 Consider recharge structures to maintain levels"
                    }
                }
            }
            .addOnFailureListener {
                tvLoading.visibility    = View.GONE
                cardAlert.visibility    = View.VISIBLE
                tvStatus.text           = "❌ Connection Error"
                tvAlertMessage.text     = "Could not load data from cloud.\nCheck your internet connection."
                tvAdvice.text           = ""
            }

        btnBack.setOnClickListener { finish() }
    }
}

