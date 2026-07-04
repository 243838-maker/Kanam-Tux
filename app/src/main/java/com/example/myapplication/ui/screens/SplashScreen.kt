package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.UserSession
import com.example.myapplication.ui.components.StylizedDrop
import com.example.myapplication.ui.theme.HeaderGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit, onNavigateToMain: () -> Unit) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    
    // Animación de escala para la gota
    val scale = remember { Animatable(0f) }
    
    LaunchedEffect(key1 = true) {
        // Ejecutar animación
        scale.animateTo(
            targetValue = 1.2f,
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            )
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        
        delay(1000) // Esperar un momento para que se vea el logo

        // Verificar sesión
        val nombre = userSession.getNombre()
        if (nombre != "Usuario") {
            onNavigateToMain()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.scale(scale.value)) {
                StylizedDrop()
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "SISMOS-DATA MX",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HeaderGreen
            )
            Text(
                text = "Monitoreo en tiempo real",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}
