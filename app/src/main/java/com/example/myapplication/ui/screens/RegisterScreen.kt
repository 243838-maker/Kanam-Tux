package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
fun RegisterScreen(onBack: () -> Unit, onNavigateToMap: () -> Unit) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    
    var n by remember { mutableStateOf("") }
    var e by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Estados para Términos y Condiciones
    var acceptedTerms by remember { mutableStateOf(false) }
    var hasReadTerms by remember { mutableStateOf(false) } 
    var showTermsDialog by remember { mutableStateOf(false) }

    ScreenContainer(onBack = onBack) {
        StylizedDrop()
        Spacer(Modifier.height(16.dp))
        Text("Crear Cuenta", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HeaderGreen)
        Spacer(Modifier.height(24.dp))

        CustomTextField(n, { n = it }, "Nombre", "Juan Pérez", Icons.Default.Person)
        CustomTextField(e, { e = it }, "Correo", "correo@ejemplo.com", Icons.Default.Email)

        CustomTextField(
            v = p,
            onV = {
                p = it
                passwordError = null
            },
            l = "Contraseña",
            p = "********",
            i = Icons.Default.Lock,
            isP = true,
            error = passwordError
        )

        // Apartado de Términos y Condiciones
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptedTerms,
                onCheckedChange = { acceptedTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = HeaderGreen)
            )
            Text("Acepto los ", fontSize = 14.sp, color = Color.Gray)
            Text(
                "términos y condiciones",
                fontSize = 14.sp,
                color = HeaderGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { 
                    showTermsDialog = true 
                    hasReadTerms = true
                }
            )
        }

        Spacer(Modifier.height(16.dp))

        CustomButton(
            t = "Crear Cuenta",
            enabled = acceptedTerms && hasReadTerms,
            onClick = {
                if (isPasswordValid(p)) {
                    // GUARDAMOS LOS DATOS Y LA CONTRASEÑA
                    userSession.saveUser(n, e)
                    userSession.savePassword(p)
                    onNavigateToMap()
                } else {
                    passwordError = "Mín. 6 caracteres, 1 Mayús. y 1 Núm."
                }
            }
        )

        Spacer(Modifier.height(16.dp))

        Row {
            Text("¿Ya tienes cuenta? ", color = Color.Gray)
            Text(
                "Inicia sesión",
                color = LinkBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() }
            )
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Aviso de Privacidad", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = """
                            1. Identidad del Responsable: El equipo desarrollador de Sismos-Data MX.
                            2. Naturaleza de la Aplicación: Análisis de información sísmica.
                            3. Datos Personales: No se recaban datos sensibles.
                            4. Finalidades: Funcionamiento técnico.
                            5. Transferencia: No se realizan ventas a terceros.
                        """.trimIndent(),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Cerrar", color = HeaderGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
