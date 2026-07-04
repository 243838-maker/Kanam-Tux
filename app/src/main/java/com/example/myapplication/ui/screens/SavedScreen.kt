package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen() {
    // ESTADO para controlar qué colonia se seleccionó
    var coloniaSeleccionada by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA)) // Fondo gris claro sutil
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Espacio para no chocar con la parte de arriba (barra de estado)
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = "Zonas de mayor riesgo activo • Tuxtla Gutiérrez",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. BANNER DE RESUMEN (El que dice "3 zonas en alerta")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEAEE))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(Color(0xFFD27D7D), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "3 zonas en alerta activa - Actualizado hace 12 min",
                    color = Color(0xFFD27D7D),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 2. LISTADO DE COLONIAS (Agrupadas por riesgo)

        // Zonas en Alerta Máxima (Rojo)
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "La Isla" }) {
            ZonaRiesgoCard("La Isla", "Desbordamiento Rio Sabinal", "2.1 m", "Alerta desde hace 3 h", "+0.4 m en 1 h", true)
        }
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "San Roque" }) {
            ZonaRiesgoCard("San Roque", "Desbordamiento Rio Sabinal", "1.8 m", "Alerta desde hace 1 h", "+0.2 m en 1 h", true)
        }
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "Río Sabinal" }) {
            ZonaRiesgoCard("Río Sabinal", "Cauce principal al límite", "2.4 m", "Alerta desde hace 5 h", "+0.6 m en 2 h", true)
        }

        // Zonas en Monitoreo (Naranja)
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "La Cañada" }) {
            ZonaRiesgoCard("La Cañada", "Escorrentía en barranca", "0.9 m", "Monitoreo activo", "↓ -0.1 m en 1 h", false, Color(0xFFE69138))
        }
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "Infonavit Terán" }) {
            ZonaRiesgoCard("Infonavit Terán", "Saturación del drenaje", "0.6 m", "Monitoreo activo", "→ Estable", false, Color(0xFFE69138))
        }

        // Zonas Estables (Azul)
        Box(modifier = Modifier.clickable { coloniaSeleccionada = "Centro" }) {
            ZonaRiesgoCard("Centro", "Encharcamiento puntual", "0.2 m", "Sin alerta activa", "↓ -0.05 m en 1 h", false, Color(0xFF4FB3D9))
        }

        // Espacio final para que el scroll permita ver la última carta arriba de la barra de navegación
        Spacer(modifier = Modifier.height(100.dp))
    }

    // SI hay una colonia seleccionada, mostramos el detalle
    if (coloniaSeleccionada != null) {
        DetallePuntoCritico(
            nombreColonia = coloniaSeleccionada!!,
            nivelHistorico = if (coloniaSeleccionada == "La Isla") "2.5 m" else "1.3 m",
            causa = "Inundación por escorrentía urbana y desbordamiento fluvial",
            onDismiss = { coloniaSeleccionada = null }
        )
    }
}

@Composable
fun ZonaRiesgoCard(
    nombre: String,
    descripcion: String,
    nivel: String,
    estado: String,
    tendencia: String,
    esAlerta: Boolean,
    colorBase: Color = Color(0xFFD27D7D) // Por defecto Rojo
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Círculo con icono de gota
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(colorBase.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = colorBase,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                            if (esAlerta) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = colorBase,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "ALERTA",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = descripcion,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Nivel a la derecha
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = nivel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = colorBase
                    )
                    Text(
                        text = "nivel actual",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Barra informativa inferior (Estado y tendencia)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colorBase.copy(alpha = 0.05f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colorBase.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = estado, fontSize = 11.sp, color = Color.DarkGray)
                    Text(
                        text = tendencia,
                        fontSize = 11.sp,
                        color = colorBase,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePuntoCritico(
    nombreColonia: String,
    nivelHistorico: String,
    causa: String,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Imagen de Cabecera con Botones
            Box(modifier = Modifier.height(200.dp).fillMaxWidth()) {
                // Imagen simulada
                Box(modifier = Modifier.fillMaxSize().background(Color.Gray)) 
                
                // Overlay oscuro
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))

                // Botón Cerrar (X)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }

                // Indicador de Ubicación
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp).background(Color.White, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFFD27D7D), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cruce Colonia $nombreColonia", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2. Información Principal
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("PUNTO CRÍTICO", fontSize = 12.sp, color = Color.Gray)
                        Text("Crítico: $nombreColonia", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    // Etiqueta de Alto Riesgo
                    Surface(color = Color(0xFFD27D7D), shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ALTO RIESGO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // 3. Datos de Historial
                InfoRow(Icons.Default.History, "Nivel Histórico Máx.", nivelHistorico)
                InfoRow(Icons.Default.Waves, "Causa principal", causa)
                InfoRow(Icons.Default.Event, "Última inundación", "2024 · 12 eventos registrados")

                HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), thickness = 0.5.dp, color = Color.LightGray)

                // 4. Acciones de Seguridad
                Text("Acciones de Seguridad", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                
                AccionCard("Evitar cruces vehiculares en zonas inundadas", "🚗")
                AccionCard("Resguardar objetos de valor a nivel elevado", "📦")
                AccionCard("Conocer las rutas de evacuación oficiales", "🗺️")

                Spacer(Modifier.height(24.dp))

                // 5. Botones de Acción
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3D2F)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Ver Recomendaciones", color = Color.White)
                    Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, modifier = Modifier.size(14.dp).padding(start = 8.dp))
                }
                
                Spacer(Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("INFORME COMPLETO", color = Color.Gray)
                }
                
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(40.dp), shape = CircleShape, color = Color(0xFFF0F4F8)) {
            Icon(icon, null, tint = Color(0xFF2C5E43), modifier = Modifier.padding(10.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AccionCard(texto: String, emoji: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(12.dp))
            Text(texto, fontSize = 13.sp, color = Color.DarkGray)
        }
    }
}
