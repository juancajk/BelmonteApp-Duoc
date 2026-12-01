package com.example.myapplication.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.ViajeEntity
import com.example.myapplication.model.Ubicacion
import com.example.myapplication.ui.theme.AzulMarinoPrimary
import com.example.myapplication.ui.theme.DoradoPrimary
import com.example.myapplication.viewmodel.ConductorViewModel
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.utils.BitmapUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapaViajeScreen(
    viajeId: String,
    viewModel: ConductorViewModel,
    navController: NavController
) {
    val viajes by viewModel.viajes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val viaje = viajes.find { it.id == viajeId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mapa del Traslado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (viaje != null) {
                            Text(
                                text = viaje.nombrePasajero,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFE8E0D5),
                    titleContentColor = AzulMarinoPrimary,
                    navigationIconContentColor = AzulMarinoPrimary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                viaje != null -> MapaViajeContenido(viaje = viaje)
                isLoading -> CircularProgressIndicator(
                    color = DoradoPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> Text(
                    text = "No se encontró el traslado seleccionado",
                    color = AzulMarinoPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun MapaViajeContenido(viaje: ViajeEntity) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var puntoSeleccionado by remember { mutableStateOf<Ubicacion?>(null) }

    val latOrigen = if (viaje.latitudOrigen != 0.0) viaje.latitudOrigen else -33.3930
    val lngOrigen = if (viaje.longitudOrigen != 0.0) viaje.longitudOrigen else -70.7858
    val latDestino = if (viaje.latitudDestino != 0.0) viaje.latitudDestino else -33.4172
    val lngDestino = if (viaje.longitudDestino != 0.0) viaje.longitudDestino else -70.6067

    val puntos = remember(viaje) {
        listOf(
            Ubicacion(
                id = 1,
                nombre = "Origen — ${viaje.nombrePasajero}",
                descripcion = "${viaje.direccionOrigen}\nFecha: ${viaje.fecha} ${viaje.hora}",
                latitud = latOrigen,
                longitud = lngOrigen
            ),
            Ubicacion(
                id = 2,
                nombre = "Destino — ${viaje.estado}",
                descripcion = viaje.direccionDestino,
                latitud = latDestino,
                longitud = lngDestino
            )
        )
    }

    val puntosActuales by rememberUpdatedState(puntos)
    val geoJsonPuntos = remember(puntos) { generarGeoJsonPuntos(puntos) }
    val geoJsonRuta = remember(puntos) { generarGeoJsonRutaViaje(puntos) }

    val centroLat = (latOrigen + latDestino) / 2.0
    val centroLng = (lngOrigen + lngDestino) / 2.0

    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }


    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            map.addOnMapClickListener { latLng ->
                val screenPoint = map.projection.toScreenLocation(latLng)
                val features = map.queryRenderedFeatures(screenPoint, "marcadores-belmonte")
                val feature = features.firstOrNull()
                if (feature != null && feature.hasProperty("id")) {
                    val id = feature.getNumberProperty("id").toInt()
                    puntoSeleccionado = puntosActuales.find { it.id == id }
                    true
                } else {
                    false
                }
            }
        }
    }

    // Carga el estilo inicial o actualiza las fuentes GeoJSON si cambia el viaje
    LaunchedEffect(viaje) {
        mapView.getMapAsync { map ->
            val ajustarCamara = {
                if (latOrigen != latDestino || lngOrigen != lngDestino) {
                    val bounds = LatLngBounds.Builder()
                        .include(LatLng(latOrigen, lngOrigen))
                        .include(LatLng(latDestino, lngDestino))
                        .build()

                    mapView.post {
                        if (mapView.width > 260 && mapView.height > 500) {
                            map.moveCamera(
                                CameraUpdateFactory.newLatLngBounds(bounds, 120, 160, 120, 320)
                            )
                        }
                    }
                } else {
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(centroLat, centroLng))
                        .zoom(13.0)
                        .build()
                }
            }

            val estiloActual = map.style
            if (estiloActual != null && estiloActual.isFullyLoaded) {
                estiloActual.getSourceAs<GeoJsonSource>("source-ruta")?.setGeoJson(geoJsonRuta)
                estiloActual.getSourceAs<GeoJsonSource>("source-puntos")?.setGeoJson(geoJsonPuntos)
                ajustarCamara()
            } else {
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(centroLat, centroLng))
                    .zoom(11.0)
                    .build()

                map.setStyle(Style.Builder().fromUri("https://tiles.openfreemap.org/styles/liberty")) { style ->
                    val drawable = ResourcesCompat.getDrawable(
                        context.resources,
                        R.drawable.ic_marcador,
                        null
                    )
                    drawable?.let { d ->
                        BitmapUtils.getBitmapFromDrawable(d)?.let { bmp ->
                            style.addImage("marcador-belmonte", bmp)
                        }
                    }

                    if (style.getSource("source-ruta") == null) {
                        style.addSource(GeoJsonSource("source-ruta", geoJsonRuta))
                    }
                    if (style.getSource("source-puntos") == null) {
                        style.addSource(GeoJsonSource("source-puntos", geoJsonPuntos))
                    }

                    if (style.getLayer("ruta-belmonte") == null) {
                        style.addLayer(
                            LineLayer("ruta-belmonte", "source-ruta").withProperties(
                                PropertyFactory.lineColor("#1E3A8A"),
                                PropertyFactory.lineWidth(5f),
                                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                            )
                        )
                    }

                    if (style.getLayer("marcadores-belmonte") == null) {
                        style.addLayer(
                            SymbolLayer("marcadores-belmonte", "source-puntos").withProperties(
                                PropertyFactory.iconImage("marcador-belmonte"),
                                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                                PropertyFactory.iconAllowOverlap(true),
                                PropertyFactory.iconIgnorePlacement(true)
                            )
                        )
                    }

                    ajustarCamara()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { mapView }
        )

        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Origen: ${viaje.direccionOrigen}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AzulMarinoPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Destino: ${viaje.direccionDestino}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD32F2F),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    puntoSeleccionado?.let { punto ->
        AlertDialog(
            onDismissRequest = { puntoSeleccionado = null },
            title = { Text(punto.nombre) },
            text = { Text(punto.descripcion) },
            confirmButton = {
                TextButton(onClick = { puntoSeleccionado = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

private fun generarGeoJsonPuntos(puntos: List<Ubicacion>): String {
    val features = JSONArray()
    puntos.forEach { punto ->
        val coordenadas = JSONArray()
            .put(punto.longitud)
            .put(punto.latitud)

        val geometry = JSONObject()
            .put("type", "Point")
            .put("coordinates", coordenadas)

        val properties = JSONObject()
            .put("id", punto.id)
            .put("nombre", punto.nombre)
            .put("descripcion", punto.descripcion)

        features.put(
            JSONObject()
                .put("type", "Feature")
                .put("geometry", geometry)
                .put("properties", properties)
        )
    }
    return JSONObject()
        .put("type", "FeatureCollection")
        .put("features", features)
        .toString()
}

private fun generarGeoJsonRutaViaje(puntos: List<Ubicacion>): String {
    val coordenadas = JSONArray()
    puntos.forEach { punto ->
        coordenadas.put(
            JSONArray()
                .put(punto.longitud)
                .put(punto.latitud)
        )
    }
    val geometry = JSONObject()
        .put("type", "LineString")
        .put("coordinates", coordenadas)

    return JSONObject()
        .put("type", "Feature")
        .put("geometry", geometry)
        .put("properties", JSONObject())
        .toString()
}