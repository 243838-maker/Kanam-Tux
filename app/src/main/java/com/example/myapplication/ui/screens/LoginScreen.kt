package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.UserSession
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*

@Composable
fun LoginScreen(
    onNavigateToMap: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgot: () -> Unit
) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }

    ScreenContainer {
        StylizedDrop()
        Spacer(Modifier.height(16.dp))
        Text("Bienvenido", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = HeaderGreen)
        Text("Inicia sesión para continuar", color = Color.Gray, fontSize = 15.sp)
        Spacer(Modifier.height(32.dp))
        
        CustomTextField(
            v = email, 
            onV = { 
                email = it
                emailError = null 
            }, 
            l = "Correo", 
            p = "correo@ejemplo.com", 
            i = Icons.Default.Email,
            error = emailError
        )
        
        CustomTextField(
            v = password,
            onV = { 
                password = it
                passwordError = null
            },
            l = "Contraseña",
            p = "********",
            i = Icons.Default.Lock,
            isP = true,
            error = passwordError
        )

        Spacer(Modifier.height(24.dp))

        CustomButton(
            t = "Iniciar Sesión",
            onClick = {
                val savedEmail = userSession.getCorreo()
                val savedPassword = userSession.getPassword()

                // --- LÓGICA DE ACCESO ADMIN ---
                if (email == "243838@gmail.com") {
                    userSession.saveUser("Administrador", email)
                    userSession.saveRole(true) // Activamos el rol de Admin
                    onNavigateToMap()
                } 
                // --- LÓGICA DE USUARIO NORMAL ---
                else if (email == savedEmail && password == savedPassword && email.isNotEmpty()) {
                    userSession.saveRole(false) // Aseguramos que no es Admin
                    onNavigateToMap()
                } else if (email != savedEmail) {
                    emailError = "Correo no registrado"
                } else {
                    passwordError = "Contraseña incorrecta"
                }
            }
        )

        Spacer(Modifier.height(32.dp))
        Text(
            "¿Olvidaste tu contraseña?", 
            color = OrangeAccent, 
            fontWeight = FontWeight.Bold, 
            modifier = Modifier.clickable { onNavigateToForgot() }
        )
        
        Row {
            Text("¿No tienes cuenta? ", color = Color.Gray)
            Text(
                "Crear cuenta", 
                color = LinkBlue, 
                fontWeight = FontWeight.Bold, 
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
        PaginationDots(0)
    }
}
