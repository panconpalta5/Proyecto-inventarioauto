package com.tuapp.inventarioauto.viewmodel

import com.tuapp.inventarioauto.model.data.local.ProductoEntity
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ProductoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProductoRepository
    private lateinit var viewModel: ProductoViewModel

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        
        // Simular el flow de productos
        val flowVacio = MutableStateFlow<List<ProductoEntity>>(emptyList())
        every { repository.productosStream } returns flowVacio
        
        viewModel = ProductoViewModel(repository)
    }

    @Test
    fun `guardarProducto con campos vacios actualiza los errores de uiState`() = runTest {
        // Ejecución con estado vacío por defecto
        viewModel.guardarProducto()

        // Verificación
        val estado = viewModel.uiState.value
        assertEquals("Campo obligatorio", estado.codigoError)
        assertEquals("Campo obligatorio", estado.nombreError)
        assertEquals("Campo obligatorio", estado.categoriaError)
        assertEquals("Debe ser un número >= 0", estado.cantidadError)
        assertEquals("Debe ser un número >= 0", estado.stockMinimoError)
    }

    @Test
    fun `guardarProducto con campos validos llama a insertProducto y actualiza estado`() = runTest {
        // Configuración
        val uiStateValido = viewModel.uiState.value.copy(
            codigo = "P001",
            nombre = "Bujía",
            categoria = "Motor",
            cantidad = "10",
            stockMinimo = "5"
        )
        viewModel.actualizarEstado(uiStateValido)

        // Ejecución
        viewModel.guardarProducto()

        // Verificación
        coVerify(exactly = 1) { repository.insertProducto(any()) }
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `registrarMovimiento Ingreso suma cantidad correctamente`() = runTest {
        // Configuración
        val productoBase = ProductoEntity(id = 1, codigo = "P1", nombre = "Aceite", categoria = "Líquidos", marca = "Mobil", cantidad = 10, stockMinimo = 5)
        
        // Ejecución
        viewModel.registrarMovimiento(productoBase, "Ingreso", 5, "Compra")

        // Verificación
        coVerify { repository.updateProducto(match { it.cantidad == 15 }) }
        coVerify { repository.insertMovimiento(match { it.cantidad == 5 && it.tipo == "Ingreso" }) }
    }

    @Test
    fun `registrarMovimiento Salida resta cantidad si hay stock suficiente`() = runTest {
        // Configuración
        val productoBase = ProductoEntity(id = 1, codigo = "P1", nombre = "Aceite", categoria = "Líquidos", marca = "Mobil", cantidad = 10, stockMinimo = 5)
        
        // Ejecución
        viewModel.registrarMovimiento(productoBase, "Venta", 3, "Venta cliente")

        // Verificación
        coVerify { repository.updateProducto(match { it.cantidad == 7 }) }
        coVerify { repository.insertMovimiento(match { it.cantidad == 3 && it.tipo == "Venta" }) }
    }

    @Test
    fun `registrarMovimiento Salida no hace nada si supera stock actual`() = runTest {
        // Configuración
        val productoBase = ProductoEntity(id = 1, codigo = "P1", nombre = "Aceite", categoria = "Líquidos", marca = "Mobil", cantidad = 2, stockMinimo = 5)
        
        // Ejecución (intentar restar 5 de un stock de 2)
        viewModel.registrarMovimiento(productoBase, "Venta", 5, "Venta cliente")

        // Verificación - No debe llamar update ni insert
        coVerify(exactly = 0) { repository.updateProducto(any()) }
        coVerify(exactly = 0) { repository.insertMovimiento(any()) }
    }

    @Test
    fun `productosBajoStock filtra correctamente productos bajo o igual al minimo`() = runTest {
        // Configuración
        val p1 = ProductoEntity(id = 1, codigo = "A1", nombre = "P1", categoria = "C", marca = "M", cantidad = 10, stockMinimo = 5) // OK
        val p2 = ProductoEntity(id = 2, codigo = "A2", nombre = "P2", categoria = "C", marca = "M", cantidad = 4, stockMinimo = 5) // BAJO
        val p3 = ProductoEntity(id = 3, codigo = "A3", nombre = "P3", categoria = "C", marca = "M", cantidad = 5, stockMinimo = 5) // IGUAL A MINIMO (DEBE SALIR)
        
        val flowProductos = MutableStateFlow(listOf(p1, p2, p3))
        every { repository.productosStream } returns flowProductos
        
        // Es necesario recrear el viewModel para que lea el mock modificado
        val viewModelTest = ProductoViewModel(repository)

        // Ejecución
        val bajoStock = viewModelTest.productosBajoStock.first()

        // Verificación
        assertEquals(2, bajoStock.size)
        assertTrue(bajoStock.contains(p2))
        assertTrue(bajoStock.contains(p3))
        assertFalse(bajoStock.contains(p1))
    }
}