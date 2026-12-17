package com.tuapp.inventarioauto.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tuapp.inventarioauto.ui.screen.LoginScreen
import com.tuapp.inventarioauto.ui.screen.CrearUsuarioScreen
import com.tuapp.inventarioauto.ui.screen.MenuScreen
import com.tuapp.inventarioauto.ui.screen.ProveedorFormScreen
import com.tuapp.inventarioauto.ui.screen.ProveedoresScreen
import com.tuapp.inventarioauto.ui.screen.ListaProductosScreen
import com.tuapp.inventarioauto.ui.screen.ProductoDetalleScreen
import com.tuapp.inventarioauto.ui.screen.ProductoFormScreen
import com.tuapp.inventarioauto.ui.screen.ScannerScreen
import com.tuapp.inventarioauto.ui.screen.ReposicionScreen
import com.tuapp.inventarioauto.viewmodel.ProductoViewModel
import com.tuapp.inventarioauto.viewmodel.ProveedorViewModel
import com.tuapp.inventarioauto.viewmodel.UsuarioViewModel
import com.tuapp.inventarioauto.viewmodel.MovimientoViewModel
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

@Composable
fun AppNavigation(
    productoViewModel: ProductoViewModel,
    proveedorViewModel: ProveedorViewModel,
    usuarioViewModel: UsuarioViewModel,
    movimientoViewModel: MovimientoViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login",
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }) + fadeOut() }
    ) {
        composable("login") {
            LoginScreen(navController = navController, viewModel = usuarioViewModel)
        }

        composable("menu_principal") {
            MenuScreen(navController = navController, usuarioViewModel = usuarioViewModel)
        }

        composable("lista_productos") {
            ListaProductosScreen(
                productoViewModel = productoViewModel,
                onNavigateToForm = {
                    productoViewModel.prepararNuevoProducto()
                    navController.navigate("formulario_producto")
                },
                onNavigateToScanner = {
                    navController.navigate("scanner")
                },
                onProductoSelected = { producto ->
                    productoViewModel.seleccionarProducto(producto)
                    producto.id?.let { movimientoViewModel.cargarMovimientosPorProducto(it) }
                    navController.navigate("detalle_producto")
                }
            )
        }

        composable("detalle_producto") {
            ProductoDetalleScreen(
                productoViewModel = productoViewModel,
                movimientoViewModel = movimientoViewModel,
                usuarioViewModel = usuarioViewModel,
                onNavigateToEdit = {
                    navController.navigate("formulario_producto")
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("formulario_producto") {
            ProductoFormScreen(
                viewModel = productoViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("scanner") {
            ScannerScreen(navController = navController, viewModel = productoViewModel)
        }

        composable("crear_usuario") {
            CrearUsuarioScreen(
                viewModel = usuarioViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("lista_proveedores") {
            ProveedoresScreen(
                viewModel = proveedorViewModel,
                onNavigateToForm = { navController.navigate("formulario_proveedor") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("formulario_proveedor") {
            ProveedorFormScreen(
                viewModel = proveedorViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("reposicion") {
            ReposicionScreen(
                productoViewModel = productoViewModel,
                movimientoViewModel = movimientoViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}