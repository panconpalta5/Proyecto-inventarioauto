package com.tuapp.inventarioauto.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.viewmodel.ProductoViewModel
import com.tuapp.inventarioauto.viewmodel.MovimientoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReposicionScreen(
    productoViewModel: ProductoViewModel,
    movimientoViewModel: MovimientoViewModel,
    onNavigateBack: () -> Unit
) {
    val productosBajoStock by productoViewModel.productosBajoStock.collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reposición de Inventario") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            if (productosBajoStock.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val buffer = 5
                        val cuerpoCorreo = buildString {
                            append("Hola,\n\nPor favor, necesitamos reponer los siguientes productos:\n\n")
                            productosBajoStock.forEach { p ->
                                val sugerido = (p.stockMinimo - p.cantidad) + buffer
                                append("- ${p.nombre} (Cód: ${p.codigo}): Solicitar $sugerido unidades (Stock actual: ${p.cantidad}, Min: ${p.stockMinimo})\n")
                            }
                            append("\nGracias.")
                        }

                        val uriText = "mailto:?subject=" + Uri.encode("Solicitud de Reposición de Inventario") +
                                "&body=" + Uri.encode(cuerpoCorreo)
                        val uri = Uri.parse(uriText)
                        val intent = Intent(Intent.ACTION_SENDTO, uri)
                        context.startActivity(Intent.createChooser(intent, "Enviar correo de reposición"))
                    },
                    icon = { Icon(Icons.Filled.Email, contentDescription = "Preparar Correo a Proveedor") },
                    text = { Text("Preparar Correo") }
                )
            }
        }
    ) { paddingValues ->
        if (productosBajoStock.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay productos con bajo stock.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(productosBajoStock) { producto ->
                    ProductoBajoStockItem(producto = producto)
                }
            }
        }
    }
}

@Composable
fun ProductoBajoStockItem(producto: Producto) {
    val buffer = 5
    val sugerido = (producto.stockMinimo - producto.cantidad) + buffer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = "Código: ${producto.codigo}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Stock Actual: ${producto.cantidad}", color = MaterialTheme.colorScheme.error)
                Text(text = "Mínimo: ${producto.stockMinimo}")
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cantidad sugerida a pedir: $sugerido",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
