package com.example.antharjalawatch

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class RechargeGuideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recharge_guide)

        val btnBack = findViewById<Button>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }
    }
}

