package com.tuapp.inventarioauto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.tuapp.inventarioauto.model.data.local.AppDatabase
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import com.tuapp.inventarioauto.navigation.AppNavigation
import com.tuapp.inventarioauto.viewmodel.ProductoViewModel
import com.tuapp.inventarioauto.ui.theme.InventarioautoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext)

        val repository = ProductoRepository(
            db.productoDao(),
            db.movimientoDao(),
            db.proveedorDao(),
            db.usuarioDao()
        )
        val viewModel = ProductoViewModel(repository)

        setContent {
            InventarioautoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(repository = repository, viewModel = viewModel)
                }
            }
        }
    }
}