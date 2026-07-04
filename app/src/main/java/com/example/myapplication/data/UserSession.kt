package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences

class UserSession(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun saveUser(nombre: String, correo: String) {
        prefs.edit().putString("nombre", nombre).putString("correo", correo).apply()
    }

    fun savePassword(pass: String) {
        prefs.edit().putString("password", pass).apply()
    }

    fun saveRole(isAdmin: Boolean) {
        prefs.edit().putBoolean("is_admin", isAdmin).apply()
    }

    fun getNombre(): String = prefs.getString("nombre", "Usuario") ?: "Usuario"
    fun getCorreo(): String = prefs.getString("correo", "correo@ejemplo.com") ?: "correo@ejemplo.com"
    fun getPassword(): String = prefs.getString("password", "") ?: ""
    
    fun isAdmin(): Boolean = prefs.getBoolean("is_admin", false)

    fun actualizarNombre(nuevoNombre: String) {
        prefs.edit().putString("nombre", nuevoNombre).apply()
    }

    fun isUserLoggedIn(): Boolean {
        return prefs.getString("nombre", null) != null
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
