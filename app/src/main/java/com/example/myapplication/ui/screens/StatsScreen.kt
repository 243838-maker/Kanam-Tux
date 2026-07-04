package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.model.VulnerableZone

// --- MODELOS DE DATOS (Definidos aquí para evitar errores de importación) ---
data class VulnerabilityData(val name: String, val frequency: Int, val color: Color)
data class MonthlyAlertData(val month: String, val alerts: Int)

@Composable
fun StatsScreen() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .verticalScroll(scrollState)
            .padding(16.dp)
            .padding(bottom = 100.dp), // Espacio para la barra flotante
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Análisis de Riesgo",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2C5E43),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 1. TARJETA: DURACIÓN PROMEDIO
        StatCard(
            title = "Duración promedio en alerta máxima",
            subtitle = "Horas hasta normalización · por colonia"
        ) {
            val zones = listOf(
                VulnerableZone("La Isla", 38, Color(0xFFD27D7D), 0.9f),
                VulnerableZone("San Roque", 29, Color(0xFFE69138), 0.7f),
                VulnerableZone("Río Sabinal", 24, Color(0xFFE69138), 0.6f),
                VulnerableZone("La Cañada", 17, Color(0xFF4FB3D9), 0.4f),
                VulnerableZone("Terán", 11, Color(0xFF4FB3D9), 0.25f),
                VulnerableZone("Centro", 6, Color(0xFF4FB3D9), 0.15f)
            )
            zones.forEachIndexed { index, zone ->
                ZoneProgressRow(index + 1, zone)
            }
        }

        // 2. TARJETA: ZONAS MÁS VULNERABLES
        StatCard(
            title = "Zonas más vulnerables",
            subtitle = "Frecuencia de alertas máximas - histórico"
        ) {
            val vulnerabilityList = listOf(
                VulnerabilityData("La Isla", 11, Color(0xFFD27D7D)),
                VulnerabilityData("San Roque", 9, Color(0xFFE69138)),
                VulnerabilityData("Rio Sab.", 8, Color(0xFFE69138)),
                VulnerabilityData("La Cañada", 4, Color(0xFF4FB3D9)),
                VulnerabilityData("Terán", 3, Color(0xFF4FB3D9)),
                VulnerabilityData("Centro", 2, Color(0xFF4FB3D9))
            )
            vulnerabilityList.forEach { VulnerabilityBarRow(it) }

            // Escala numérica inferior
            Row(modifier = Modifier.fillMaxWidth().padding(start = 75.dp, top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("0", "3", "6", "9", "12").forEach { Text(it, fontSize = 10.sp, color = Color.LightGray) }
            }
        }

        // 3. TARJETA: TENDENCIAS DE TEMPORADA
        StatCard(
            title = "Tendencias de temporada",
            subtitle = "Alertas por mes · 2025 vs. promedio hist."
        ) {
            val monthlyData = listOf(
                MonthlyAlertData("E", 2), MonthlyAlertData("F", 1), MonthlyAlertData("M", 2),
                MonthlyAlertData("A", 3), MonthlyAlertData("M", 5), MonthlyAlertData("J", 7),
                MonthlyAlertData("J", 9), MonthlyAlertData("A", 10), MonthlyAlertData("S", 11),
                MonthlyAlertData("O", 12), MonthlyAlertData("N", 4), MonthlyAlertData("D", 2)
            )
            Column {
                Row(modifier = Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                    monthlyData.forEach { data ->
                        Box(modifier = Modifier.width(8.dp).fillMaxHeight(data.alerts / 12f).background(Color(0xFF2C3E50), CircleShape))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    monthlyData.forEach { Text(it.month, fontSize = 10.sp, color = Color.Gray) }
                }
            }
        }
    }
}

// --- COMPONENTES DE APOYO ---

@Composable
fun VulnerabilityBarRow(data: VulnerabilityData) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(data.name, modifier = Modifier.width(70.dp), fontSize = 12.sp, textAlign = TextAlign.End)
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f).height(12.dp).background(Color(0xFFF1F3F6), CircleShape)) {
            Box(modifier = Modifier.fillMaxWidth(data.frequency / 12f).fillMaxHeight().background(data.color, CircleShape))
        }
    }
}

@Composable
fun ZoneProgressRow(number: Int, zone: VulnerableZone) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$number", modifier = Modifier.width(20.dp), color = Color.LightGray, fontSize = 12.sp)
        Text(zone.name, modifier = Modifier.width(85.dp), fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Box(modifier = Modifier.weight(1f).height(8.dp).background(Color(0xFFF1F3F6), CircleShape)) {
            Box(modifier = Modifier.fillMaxWidth(zone.percentage).fillMaxHeight().background(zone.color, CircleShape))
        }
        Text("${zone.hours}h", modifier = Modifier.width(35.dp), textAlign = TextAlign.End, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}