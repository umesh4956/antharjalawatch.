package com.example.antharjalawatch

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddBorewellActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_borewell)

        // --- Find all views ---
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etOwner    = findViewById<EditText>(R.id.etOwner)
        val etDepth    = findViewById<EditText>(R.id.etDepth)
        val etYear     = findViewById<EditText>(R.id.etYear)
        val etYield    = findViewById<EditText>(R.id.etYield)
        val etNotes    = findViewById<EditText>(R.id.etNotes)
        val rgStatus   = findViewById<RadioGroup>(R.id.rgStatus)
        val btnSave    = findViewById<Button>(R.id.btnSave)
        val btnCancel  = findViewById<Button>(R.id.btnCancel)

        // --- Save Button Logic ---
        btnSave.setOnClickListener {

            // Step 1: Read inputs
            val location = etLocation.text.toString().trim()
            val owner    = etOwner.text.toString().trim()
            val depth    = etDepth.text.toString().trim()
            val year     = etYear.text.toString().trim()
            val yield    = etYield.text.toString().trim()
            val notes    = etNotes.text.toString().trim()

            // Step 2: Get selected status
            val selectedStatusId = rgStatus.checkedRadioButtonId
            val statusBtn = findViewById<RadioButton>(selectedStatusId)
            val status = statusBtn?.text.toString()

            // Step 3: Validate required fields
            if (location.isEmpty()) {
                etLocation.error = "Location is required"
                etLocation.requestFocus()
                return@setOnClickListener
            }
            if (depth.isEmpty()) {
                etDepth.error = "Depth is required"
                etDepth.requestFocus()
                return@setOnClickListener
            }
            if (year.isEmpty()) {
                etYear.error = "Year is required"
                etYear.requestFocus()
                return@setOnClickListener
            }
            if (yield.isEmpty()) {
                etYield.error = "Yield is required"
                etYield.requestFocus()
                return@setOnClickListener
            }

            // Step 4: Pack data into Intent to send back
            val resultIntent = Intent()
            resultIntent.putExtra("location", location)
            resultIntent.putExtra("owner", owner)
            resultIntent.putExtra("depth", depth)
            resultIntent.putExtra("year", year)
            resultIntent.putExtra("yield", yield)
            resultIntent.putExtra("status", status)
            resultIntent.putExtra("notes", notes)

            // Step 5: Set result and close
            setResult(RESULT_OK, resultIntent)
            Toast.makeText(this, "✅ Borewell saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }

        // --- Cancel Button ---
        btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}

