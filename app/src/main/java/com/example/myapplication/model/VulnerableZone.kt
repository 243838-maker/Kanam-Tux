package com.example.myapplication.model

import androidx.compose.ui.graphics.Color

data class VulnerableZone(
    val name: String,
    val hours: Int,
    val color: Color,
    val percentage: Float // Valor de 0.0 a 1.0 para la barra
)
