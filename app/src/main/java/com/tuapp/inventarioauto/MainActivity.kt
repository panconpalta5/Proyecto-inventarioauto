package com.tuapp.inventarioauto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.tuapp.inventarioauto.model.network.MovimientoApi
import com.tuapp.inventarioauto.model.network.ProductoApi
import com.tuapp.inventarioauto.model.network.ProveedorApi
import com.tuapp.inventarioauto.model.network.RetrofitInstance
import com.tuapp.inventarioauto.model.network.UsuarioApi
import com.tuapp.inventarioauto.model.repository.MovimientoRepository
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import com.tuapp.inventarioauto.model.repository.ProveedorRepository
import com.tuapp.inventarioauto.model.repository.UsuarioRepository
import com.tuapp.inventarioauto.navigation.AppNavigation
import com.tuapp.inventarioauto.viewmodel.MovimientoViewModel
import com.tuapp.inventarioauto.viewmodel.ProductoViewModel
import com.tuapp.inventarioauto.viewmodel.ProveedorViewModel
import com.tuapp.inventarioauto.viewmodel.UsuarioViewModel
import com.tuapp.inventarioauto.ui.theme.InventarioautoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val api = RetrofitInstance.api

        val productoRepository = ProductoRepository(api.create(ProductoApi::class.java))
        val proveedorRepository = ProveedorRepository(api.create(ProveedorApi::class.java))
        val usuarioRepository = UsuarioRepository(api.create(UsuarioApi::class.java))
        val movimientoRepository = MovimientoRepository(api.create(MovimientoApi::class.java))

        val productoViewModel = ProductoViewModel(productoRepository)
        val proveedorViewModel = ProveedorViewModel(proveedorRepository)
        val usuarioViewModel = UsuarioViewModel(usuarioRepository)
        val movimientoViewModel = MovimientoViewModel(movimientoRepository, productoRepository)

        setContent {
            InventarioautoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        productoViewModel = productoViewModel,
                        proveedorViewModel = proveedorViewModel,
                        usuarioViewModel = usuarioViewModel,
                        movimientoViewModel = movimientoViewModel
                    )
                }
            }
        }
    }
}