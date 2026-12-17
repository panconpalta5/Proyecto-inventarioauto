package com.tuapp.inventarioauto.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tuapp.inventarioauto.viewmodel.ProductoViewModel
import com.tuapp.inventarioauto.viewmodel.MovimientoViewModel
import com.tuapp.inventarioauto.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoDetalleScreen(
    productoViewModel: ProductoViewModel,
    movimientoViewModel: MovimientoViewModel,
    usuarioViewModel: UsuarioViewModel,
    onNavigateToEdit: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val producto by productoViewModel.productoSeleccionado.collectAsState()
    val movimientos by movimientoViewModel.movimientos.collectAsState()
    val usuarioActivo by usuarioViewModel.usuarioActual.collectAsState()

    val opcionesMovimiento = listOf(
        "Ingreso (compra/recepción)",
        "Venta (al cliente)",
        "Consumo (uso en servicio mecánico)",
        "Ajuste y devolución"
    )
    var mostrarDialogoMovimiento by remember { mutableStateOf(false) }
    var tipoMovimiento by remember { mutableStateOf(opcionesMovimiento[0]) }
    var cantidadMovimiento by remember { mutableStateOf("") }
    var motivoMovimiento by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Producto") },
                actions = {
                    IconButton(onClick = onNavigateToEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Producto")
                    }
                }
            )
        }
    ) { paddingValues ->
        producto?.let { prod ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text("Nombre: ${prod.nombre}", style = MaterialTheme.typography.headlineSmall)
                Text("Código: ${prod.codigo}", style = MaterialTheme.typography.bodyLarge)
                Text("Categoría: ${prod.categoria}", style = MaterialTheme.typography.bodyLarge)
                Text("Marca: ${prod.marca}", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Inventario", style = MaterialTheme.typography.titleMedium)
                        Text("Cantidad Actual: ${prod.cantidad}")
                        Text("Stock Mínimo: ${prod.stockMinimo}")
                        Text("Ubicación: ${prod.ubicacion.ifBlank { "N/A" }}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { mostrarDialogoMovimiento = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Registrar Movimiento (Ingreso/Salida)")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Historial de Movimientos", style = MaterialTheme.typography.titleMedium)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                if (movimientos.isEmpty()) {
                    Text("No hay movimientos recientes registrados.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(movimientos) { mov ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = mov.tipo, style = MaterialTheme.typography.titleMedium)
                                        Text(text = mov.fecha, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(text = "Cantidad: ${mov.cantidad}", style = MaterialTheme.typography.bodyMedium)
                                    if (mov.motivo.isNotBlank()) {
                                        Text(text = "Motivo: ${mov.motivo}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                if (usuarioActivo?.rol == "admin") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            productoViewModel.eliminarProductoSeleccionado {
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Eliminar Producto")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver")
                }
            }

            if (mostrarDialogoMovimiento) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoMovimiento = false },
                    title = { Text("Registrar Movimiento") },
                    text = {
                        Column {
                            Text("Tipo de Movimiento", style = MaterialTheme.typography.labelMedium)
                            opcionesMovimiento.forEach { opcion ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { tipoMovimiento = opcion }
                                ) {
                                    RadioButton(
                                        selected = tipoMovimiento == opcion,
                                        onClick = { tipoMovimiento = opcion }
                                    )
                                    Text(text = opcion, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = cantidadMovimiento,
                                onValueChange = { cantidadMovimiento = it },
                                label = { Text("Cantidad") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                isError = cantidadMovimiento.isNotBlank() && (cantidadMovimiento.toIntOrNull() == null || cantidadMovimiento.toInt() <= 0)
                            )
                            if (cantidadMovimiento.isNotBlank() && (cantidadMovimiento.toIntOrNull() == null || cantidadMovimiento.toInt() <= 0)) {
                                Text("La cantidad debe ser mayor a 0", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = motivoMovimiento,
                                onValueChange = { motivoMovimiento = it },
                                label = { Text("Motivo (Opcional)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val cantidad = cantidadMovimiento.toIntOrNull() ?: 0
                            if (cantidad != 0) {
                                movimientoViewModel.registrarMovimiento(prod, tipoMovimiento, cantidad, motivoMovimiento)
                                mostrarDialogoMovimiento = false
                                cantidadMovimiento = ""
                                motivoMovimiento = ""
                            }
                        }) {
                            Text("Guardar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogoMovimiento = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}