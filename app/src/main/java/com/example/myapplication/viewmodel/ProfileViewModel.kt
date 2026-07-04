package com.example.myapplication.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.UserProfile

class ProfileViewModel : ViewModel() {
    // Estado del usuario (esto vendrá del Back-end)
    var user by mutableStateOf(UserProfile(
        name = "Ana González",
        email = "ana.gonzalez@unach.mx"
    ))
        private set

    // Funciones para actualizar (listas para llamar a la API REST)
    fun updateNotifications(general: Boolean, rain: Boolean, zones: Boolean) {
        user = user.copy(
            notificationsGeneral = general,
            notificationsRain = rain,
            notificationsZones = zones
        )
    }

    fun logout() {
        // Aquí agregarás la lógica para borrar el token y salir
    }
}
