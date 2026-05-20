package com.example.antharjalawatch

// Data class to hold one borewell entry
data class Borewell(
    val location: String,
    val owner: String,
    val depth: String,
    val year: String,
    val yield: String,
    val status: String,
    val notes: String
)

