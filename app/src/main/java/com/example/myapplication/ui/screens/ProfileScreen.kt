package com.example.myapplication.ui.screens

import android.util.Patterns
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.UserSession
import com.example.myapplication.ui.theme.HeaderGreen
import com.example.myapplication.viewmodel.ProfileViewModel

// --- FUNCIONES DE VALIDACIÓN (ESTO ARREGLA TUS ERRORES ROJOS) ---
fun isEmailValid(email: String): Boolean {
    return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

fun isPasswordSecure(password: String): Boolean {
    // Mínimo 6 caracteres, una Mayúscula y un Número
    return password.length >= 6 &&
            password.any { it.isUpperCase() } &&
            password.any { it.isDigit() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }

    // Estados de perfil
    var nombre by remember { mutableStateOf(userSession.getNombre()) }
    val correo = userSession.getCorreo()
    var esEditable by remember { mutableStateOf(false) }

    // --- ESTADOS PARA EL CAMBIO DE CONTRASEÑA ---
    var mostrarSheetPass by remember { mutableStateOf(false) }
    var pasoActual by remember { mutableIntStateOf(1) }
    var codigoIngresado by remember { mutableStateOf("") }
    var nuevaPass by remember { mutableStateOf("") }
    var confirmarPass by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 100.dp)
    ) {
        // --- CABECERA EDITABLE ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(70.dp).background(Color.LightGray, CircleShape), Alignment.Center) {
                Icon(Icons.Default.Person, null, modifier = Modifier.size(40.dp), tint = Color.White)
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                if (esEditable) {
                    TextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        textStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent
                        )
                    )
                } else {
                    Text(nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(correo, color = Color.Gray, fontSize = 14.sp)
                }
            }
            IconButton(
                onClick = {
                    if (esEditable) {
                        userSession.actualizarNombre(nombre)
                    }
                    esEditable = !esEditable
                },
                modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
            ) {
                Icon(
                    imageVector = if (esEditable) Icons.Default.Check else Icons.Default.Edit,
                    contentDescription = null,
                    tint = if (esEditable) HeaderGreen else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- NOTIFICACIONES ---
        SectionTitle("NOTIFICACIONES")
        ProfileCard {
            SettingSwitchRow(Icons.Outlined.Notifications, "Notificaciones Generales", "Recibe avisos de la app", true)
            SettingSwitchRow(Icons.Outlined.Umbrella, "Alertas de Lluvia Extrema", "CONAGUA - precipitación crítica", true)
        }

        // --- GUÍA Y TRANSPARENCIA ---
        SectionTitle("GUÍA Y TRANSPARENCIA")
        ProfileCard {
            SettingClickableRow(Icons.Outlined.Info, "Acerca de los Datos / Fuentes", "CONAGUA - CENAPRED - SMN")
            SettingClickableRow(Icons.Outlined.Layers, "Simbología del Mapa", "Significado de los colores de riesgo")

            Column(Modifier.padding(start = 48.dp, top = 8.dp, bottom = 16.dp)) {
                MiniLegendItem("Rojo — Riesgo Alto", "Desbordamiento inminente", Color(0xFFD27D7D))
                MiniLegendItem("Amarillo — Riesgo Medio", "Zona susceptible", Color(0xFFE69138))
                MiniLegendItem("Azul — Riesgo Bajo", "Afectaciones menores", Color(0xFF4FB3D9))
            }
        }

        // --- CUENTA ---
        SectionTitle("GESTIÓN DE CUENTA")
        ProfileCard {
            Row(
                modifier = Modifier.fillMaxWidth().clickable {
                    if (isEmailValid(correo)) {
                        pasoActual = 1
                        errorValidacion = null
                        mostrarSheetPass = true
                    }
                }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(36.dp).background(Color(0xFFF1F3F6), CircleShape), Alignment.Center) {
                    Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(20.dp), tint = Color.DarkGray)
                }
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text("Cambiar Contraseña", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("Verificación por correo necesaria", fontSize = 11.sp, color = Color.Gray)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
            }

            SettingClickableRow(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                title = "Cerrar Sesión",
                textColor = Color(0xFFD27D7D),
                onClick = {
                    userSession.logout()
                    onLogout()
                }
            )
        }
    }

    // --- BOTTOM SHEET PARA CAMBIAR CONTRASEÑA ---
    if (mostrarSheetPass) {
        ModalBottomSheet(
            onDismissRequest = { mostrarSheetPass = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth().padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (pasoActual) {
                    1 -> {
                        Icon(Icons.Outlined.Email, null, modifier = Modifier.size(60.dp), tint = HeaderGreen)
                        Text("Verificar Correo", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                        Text("Enviaremos un código a:\n$correo", textAlign = TextAlign.Center, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))

                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = { pasoActual = 2 },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Enviar Código")
                        }
                    }
                    2 -> {
                        Text("Ingresa el Código", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Se envió un código de 6 dígitos", color = Color.Gray)
                        Spacer(Modifier.height(24.dp))
                        OutlinedTextField(
                            value = codigoIngresado,
                            onValueChange = { if(it.length <= 6) codigoIngresado = it },
                            label = { Text("Código") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (codigoIngresado.length == 6) pasoActual = 3
                                else errorValidacion = "El código debe tener 6 dígitos"
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Verificar Código")
                        }
                    }
                    3 -> {
                        Text("Nueva Contraseña", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = nuevaPass,
                            onValueChange = { nuevaPass = it; errorValidacion = null },
                            label = { Text("Nueva Contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = confirmarPass,
                            onValueChange = { confirmarPass = it; errorValidacion = null },
                            label = { Text("Confirmar Contraseña") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        errorValidacion?.let {
                            Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                        }

                        Spacer(Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (!isPasswordSecure(nuevaPass)) {
                                    errorValidacion = "Mín. 6 caracteres, 1 Mayús. y 1 Número"
                                } else if (nuevaPass != confirmarPass) {
                                    errorValidacion = "Las contraseñas no coinciden"
                                } else {
                                    userSession.savePassword(nuevaPass)
                                    mostrarSheetPass = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = HeaderGreen),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Guardar Cambios")
                        }
                    }
                }
            }
        }
    }
}

// --- COMPONENTES AUXILIARES ---

@Composable
fun SectionTitle(title: String) {
    Text(title, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 8.dp), fontWeight = FontWeight.Bold)
}

@Composable
fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        content = content
    )
}

@Composable
fun SettingSwitchRow(icon: ImageVector, title: String, sub: String, state: Boolean) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).background(Color(0xFFF1F3F6), CircleShape), Alignment.Center) {
            Icon(icon, null, modifier = Modifier.size(20.dp), tint = Color.DarkGray)
        }
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(sub, fontSize = 11.sp, color = Color.Gray)
        }
        Switch(checked = state, onCheckedChange = { }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = HeaderGreen))
    }
}

@Composable
fun SettingClickableRow(icon: ImageVector, title: String, sub: String? = null, textColor: Color = Color.Black, onClick: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).background(Color(0xFFF1F3F6), CircleShape), Alignment.Center) {
            Icon(icon, null, modifier = Modifier.size(20.dp), tint = if (textColor != Color.Black) textColor else Color.DarkGray)
        }
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = textColor)
            if (sub != null) Text(sub, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
    }
}

@Composable
fun MiniLegendItem(title: String, sub: String, color: Color) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color, CircleShape))
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
            Text(sub, fontSize = 10.sp, color = Color.Gray)
        }
    }
}