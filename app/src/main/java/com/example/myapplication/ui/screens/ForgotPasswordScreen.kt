package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    
    ScreenContainer(onBack = onBack) {
        StylizedDrop()
        Spacer(Modifier.height(16.dp))
        Text("Recuperar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = HeaderGreen)
        Spacer(Modifier.height(32.dp))
        
        CustomTextField(email, { email = it }, "Correo", "correo@ejemplo.com", Icons.Default.Email)
        
        Spacer(Modifier.height(32.dp))
        CustomButton(
            t = "Enviar",
            onClick = {
                // Lógica de recuperación aquí
            }
        )
        Text(
            "Volver", 
            color = LinkBlue, 
            modifier = Modifier.clickable { onBack() }, 
            fontWeight = FontWeight.Bold
        )
    }
}
