package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.HeaderGreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// --- MODELOS DE DATOS ---
data class WeatherResponse(val current: CurrentData)
data class CurrentData(val precipitation: Float)

data class Colonia(
    val nombre: String,
    val coordenadas: LatLng,
    val nivelRiesgo: String,
    val colorRiesgo: Color
)

// Base de datos local de colonias críticas
val listaColoniasTuxtla = listOf(
    Colonia("Terán", LatLng(16.7460, -93.1670), "Alto", Color(0xFFD27D7D)),
    Colonia("San Roque", LatLng(16.7490, -93.1110), "Medio", Color(0xFFE69138)),
    Colonia("Plan de Ayala", LatLng(16.7660, -93.1780), "Bajo", Color(0xFF4FB3D9)),
    Colonia("Centro", LatLng(16.7527, -93.1167), "Bajo", Color(0xFF4FB3D9)),
    Colonia("La Isla", LatLng(16.7610, -93.1020), "Crítico", Color(0xFFD27D7D)),
    Colonia("Paso Limón", LatLng(16.7680, -93.0850), "Medio", Color(0xFFE69138)),
    Colonia("La Cañada", LatLng(16.7720, -93.1250), "Medio", Color(0xFFE69138)),
    Colonia("Río Sabinal", LatLng(16.7580, -93.1050), "Crítico", Color(0xFFD27D7D))
)

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getRain(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "precipitation"
    ): WeatherResponse
}

@Composable
fun MapScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var searchQuery by remember { mutableStateOf("") }

    // --- ESTADOS DE UBICACIÓN Y LLUVIA ---
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    var mmLluvia by remember { mutableFloatStateOf(0f) }
    var mostrarAlerta by remember { mutableStateOf(false) }
    var nivelCritico by remember { mutableStateOf("BAJO") }

    val tuxtlaBounds = remember {
        LatLngBounds(LatLng(16.7200, -93.1900), LatLng(16.8000, -93.0500))
    }
    val tuxtlaCentro = LatLng(16.7530, -93.1158)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(tuxtlaCentro, 13.5f)
    }

    // --- LÓGICA DE BÚSQUEDA AUTOMÁTICA ---
    LaunchedEffect(searchQuery) {
        val resultado = listaColoniasTuxtla.find { 
            it.nombre.contains(searchQuery.trim(), ignoreCase = true) 
        }

        if (resultado != null && searchQuery.length >= 3) {
            scope.launch {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLngZoom(resultado.coordenadas, 15.5f),
                    durationMs = 1500
                )
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasLocationPermission = isGranted }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                    location?.let {
                        val latLng = LatLng(it.latitude, it.longitude)
                        userLocation = latLng
                        scope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                        }
                    }
                }
            } catch (e: SecurityException) { e.printStackTrace() }
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(userLocation) {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(WeatherApi::class.java)

        while(true) {
            try {
                // --- BLOQUE DE PRUEBA FORZADA ---
                // Comenta estas 3 líneas después de tu prueba para volver a la realidad
                mmLluvia = 14.8f      // Forzamos lluvia fuerte
                mostrarAlerta = true   // Forzamos que aparezca la tarjeta
                nivelCritico = "CRÍTICO" // Forzamos el color rojo de peligro
                
                /* LÓGICA REAL (COMENTADA TEMPORALMENTE)
                val lat = userLocation?.latitude ?: 16.7530
                val lon = userLocation?.longitude ?: -93.1158
                val data = api.getRain(lat, lon)
                mmLluvia = data.current.precipitation
                mostrarAlerta = mmLluvia > 0.1f
                nivelCritico = when {
                    mmLluvia > 10f -> "CRÍTICO"
                    mmLluvia > 2f -> "MEDIO"
                    else -> "BAJO"
                }
                */
            } catch (e: Exception) { e.printStackTrace() }
            delay(300000) // 5 min
        }
    }

    val mapStyleJson = """
        [
          { "featureType": "administrative", "elementType": "labels", "stylers": [{ "visibility": "off" }] },
          { "featureType": "landscape", "stylers": [{ "color": "#f5f5f5" }] },
          { "featureType": "poi", "stylers": [{ "visibility": "off" }] },
          { "featureType": "road", "elementType": "labels", "stylers": [{ "visibility": "on" }] }
        ]
    """.trimIndent()

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = hasLocationPermission,
                minZoomPreference = 13f,
                maxZoomPreference = 18f,
                mapStyleOptions = MapStyleOptions(mapStyleJson)
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                rotationGesturesEnabled = false,
                tiltGesturesEnabled = false,
                myLocationButtonEnabled = false
            )
        ) {
            // Dibujamos las zonas de riesgo en el mapa
            listaColoniasTuxtla.forEach { colonia ->
                Circle(
                    center = colonia.coordenadas,
                    radius = 400.0,
                    fillColor = colonia.colorRiesgo.copy(alpha = 0.25f),
                    strokeColor = colonia.colorRiesgo.copy(alpha = 0.6f),
                    strokeWidth = 3f
                )
                
                Marker(
                    state = MarkerState(position = colonia.coordenadas),
                    title = colonia.nombre,
                    snippet = "Riesgo: ${colonia.nivelRiesgo}",
                    alpha = 0.8f
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 60.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxSize(),
                    placeholder = { Text("Buscar colonia en Tuxtla...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF2C5E43)
                    ),
                    singleLine = true
                )
            }

            AnimatedVisibility(
                visible = mostrarAlerta,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.padding(top = 12.dp).fillMaxWidth(0.95f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if(nivelCritico == "CRÍTICO") Color(0xFFD27D7D) else Color(0xFFE69138)
                    ),
                    elevation = CardDefaults.cardElevation(4.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                            Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.padding(8.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("RIESGO $nivelCritico EN TU ZONA", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 14.sp)
                            Text("Precipitación: $mmLluvia mm/h detectada", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        SmallFloatingActionButton(
            onClick = {
                if (!hasLocationPermission) {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                } else {
                    userLocation?.let {
                        scope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(it, 16f))
                        }
                    }
                }
            },
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 120.dp, start = 20.dp),
            containerColor = Color.White,
            contentColor = Color(0xFF2C5E43)
        ) {
            Icon(Icons.Default.MyLocation, "Mi ubicación")
        }

        Card(
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 120.dp, end = 20.dp).width(140.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Nivel de riesgo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                RiskItem("Alto", Color(0xFFD27D7D))
                RiskItem("Medio", Color(0xFFE69138))
                RiskItem("Bajo", Color(0xFF4FB3D9))
            }
        }
    }

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            val target = cameraPositionState.position.target
            if (!tuxtlaBounds.contains(target)) {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(tuxtlaCentro, 13.5f))
            }
        }
    }
}

@Composable
fun RiskItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, fontSize = 11.sp, color = Color.Gray)
    }
}
