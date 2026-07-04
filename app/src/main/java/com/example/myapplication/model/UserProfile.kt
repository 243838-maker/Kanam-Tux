package com.example.myapplication.model

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val notificationsGeneral: Boolean = true,
    val notificationsRain: Boolean = true,
    val notificationsZones: Boolean = false
)
