package com.example.myapplication.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication.viewmodel.QrViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning


import com.example.myapplication.ui.theme.AzulMarinoPrimary
import com.example.myapplication.ui.theme.DoradoPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscanerQRScreen(
    navController: NavController,
    qrViewModel: QrViewModel = viewModel()
) {
    val context = LocalContext.current
    val contenidoQR by qrViewModel.contenidoQR.collectAsStateWithLifecycle()

    val opciones = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
    }

    val scanner = remember(context, opciones) {
        GmsBarcodeScanning.getClient(context, opciones)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear Código QR", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulMarinoPrimary)
            )
        },
        containerColor = Color(0xFFF9F8F6)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Icono QR",
                modifier = Modifier.size(120.dp),
                tint = AzulMarinoPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    scanner.startScan()
                        .addOnSuccessListener { barcode ->
                            val contenido = barcode.rawValue.orEmpty()
                            qrViewModel.guardarQR(contenido)
                            Toast.makeText(context, "Escaneo exitoso", Toast.LENGTH_SHORT).show()
                        }
                        .addOnCanceledListener {

                        }
                        .addOnFailureListener { error ->
                            Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
                        }
                },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DoradoPrimary),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("ABRIR CÁMARA", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (contenidoQR.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resultado del Código:", fontWeight = FontWeight.Bold, color = AzulMarinoPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(contenidoQR, color = Color.DarkGray)
                    }
                }
            } else {
                Text(
                    text = "Todavía no se ha escaneado ningún código",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            TextButton(onClick = { navController.popBackStack() }) {
                Text("Volver", color = AzulMarinoPrimary)
            }
        }
    }
}