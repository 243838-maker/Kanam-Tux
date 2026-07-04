package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.HeaderGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(onLogout: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Administración", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = HeaderGreen),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar Sesión", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F9FC))
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Resumen General de la App",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 20.dp)
            )

            // TARJETAS ESTADÍSTICAS
            AdminStatCard("Total de Usuarios", "1,254", Icons.Default.Group, Color(0xFF4FB3D9))
            AdminStatCard("Satisfacción Global", "94%", Icons.Default.ThumbUp, Color(0xFFE69138))
            AdminStatCard("Búsquedas del Mes", "8,432", Icons.Default.Search, Color(0xFF2C5E43))
            
            Spacer(modifier = Modifier.height(30.dp))
            
            Text(
                "Nota: Estos datos se actualizan cada 24 horas.",
                fontSize = 12.sp,
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun AdminStatCard(titulo: String, valor: String, icono: ImageVector, color: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = color.copy(alpha = 0.1f)
            ) {
                Icon(icono, null, tint = color, modifier = Modifier.padding(14.dp))
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(titulo, fontSize = 14.sp, color = Color.Gray)
                Text(valor, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            }
        }
    }
}
