package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

// He borrado SavedScreen de aquí porque ya tienes el archivo SavedScreen.kt
// Puedes usar este archivo para crear otras pantallas temporales si las necesitas.

@Composable
fun GenericPlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Pantalla de $name", fontSize = 20.sp)
    }
}