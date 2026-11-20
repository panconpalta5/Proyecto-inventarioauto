package com.tuapp.inventarioauto.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tuapp.inventarioauto.model.repository.ProductoRepository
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

@Composable
fun AppNavigation(
    repository: ProductoRepository,
    viewModel: ProductoViewModel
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
            LoginScreen(navController = navController, viewModel = viewModel)
        }

        composable("menu_principal") {
            MenuScreen(navController = navController, viewModel = viewModel)
        }

        composable("lista_productos") {
            ListaProductosScreen(
                productosStream = repository.productosStream,
                onNavigateToForm = {
                    viewModel.prepararNuevoProducto()
                    navController.navigate("formulario_producto")
                },
                onNavigateToScanner = {
                    navController.navigate("scanner")
                },
                onProductoSelected = { producto ->
                    viewModel.seleccionarProducto(producto)
                    navController.navigate("detalle_producto")
                }
            )
        }

        composable("detalle_producto") {
            ProductoDetalleScreen(
                viewModel = viewModel,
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
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("scanner") {
            ScannerScreen(navController = navController, viewModel = viewModel)
        }

        composable("crear_usuario") {
            CrearUsuarioScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("lista_proveedores") {
            ProveedoresScreen(
                viewModel = viewModel,
                onNavigateToForm = { navController.navigate("formulario_proveedor") },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("formulario_proveedor") {
            ProveedorFormScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("reposicion") {
            ReposicionScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}