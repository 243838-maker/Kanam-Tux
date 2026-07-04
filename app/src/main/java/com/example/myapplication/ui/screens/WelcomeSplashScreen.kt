package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.UserSession
import com.example.myapplication.ui.components.StylizedDrop
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CircleShape


@Composable
fun WelcomeSplashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val userSession = remember { UserSession(context) }
    val nombre = userSession.getNombre()
    
    // Animación de los círculos
    val infiniteTransition = rememberInfiniteTransition(label = "circles")
    val radiusMultiplier by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radius"
    )

    LaunchedEffect(Unit) {
        delay(3500) // 3.5 segundos de bienvenida
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A4326)), // Verde oscuro de la imagen
        contentAlignment = Alignment.Center
    ) {
        // Círculos concéntricos decorativos
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = size / 2f
            val baseRadius = 120.dp.toPx()
            
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = baseRadius * radiusMultiplier,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = (baseRadius + 50.dp.toPx()) * radiusMultiplier,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.03f),
                radius = (baseRadius + 110.dp.toPx()) * radiusMultiplier,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Contenedor del logo con desfoque/transparencia
            Surface(
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.size(90.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    StylizedDrop()
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "BIENVENIDO DE NUEVO",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Texto: Hola, Ana (con el nombre en negrita)
            Text(
                text = buildAnnotatedString {
                    append("Hola, ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(nombre)
                    }
                },
                color = Color.White,
                fontSize = 32.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Tu ciudad, protegida.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 15.sp
            )
            Text(
                text = "Tuxtla Gutiérrez, Chiapas.",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 13.sp
            )
            
            Spacer(modifier = Modifier.height(60.dp))
            
            // Línea decorativa con punto
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(Modifier.width(40.dp).height(1.dp).background(Color.White.copy(alpha = 0.2f)))
                Box(Modifier.padding(horizontal = 8.dp).size(6.dp).background(Color(0xFFE69138), CircleShape))
                Box(Modifier.width(40.dp).height(1.dp).background(Color.White.copy(alpha = 0.2f)))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Tres puntos de carga
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(Modifier.size(4.dp).background(Color.White.copy(alpha = 0.3f), CircleShape))
                }
            }
        }
    }
}
