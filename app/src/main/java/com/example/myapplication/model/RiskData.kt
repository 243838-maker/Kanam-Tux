package com.example.myapplication.model

data class RiskData(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val riskLevel: String, // e.g., "LOW", "MEDIUM", "HIGH"
    val description: String? = null
)
