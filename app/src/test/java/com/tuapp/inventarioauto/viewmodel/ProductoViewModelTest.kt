package com.tuapp.inventarioauto.viewmodel

import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProductoRepository
    private lateinit var viewModel: ProductoViewModel

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        
        val flowVacio = MutableStateFlow<List<Producto>>(emptyList())
        every { repository.getProductos() } returns flowVacio
        
        viewModel = ProductoViewModel(repository)
    }

    @Test
    fun `guardarProducto con campos vacios actualiza los errores de uiState`() = runTest {
        viewModel.guardarProducto()

        val estado = viewModel.uiState.value
        assertEquals("Campo obligatorio", estado.codigoError)
        assertEquals("Campo obligatorio", estado.nombreError)
        assertEquals("Campo obligatorio", estado.categoriaError)
        assertEquals("Debe ser un número >= 0", estado.cantidadError)
        assertEquals("Debe ser un número >= 0", estado.stockMinimoError)
    }

    @Test
    fun `guardarProducto con campos validos llama a insertProducto y actualiza estado`() = runTest {
        val uiStateValido = viewModel.uiState.value.copy(
            codigo = "P001",
            nombre = "Bujía",
            categoria = "Motor",
            cantidad = "10",
            stockMinimo = "5"
        )
        viewModel.actualizarEstado(uiStateValido)

        viewModel.guardarProducto()

        coVerify(exactly = 1) { repository.insertProducto(any()) }
        assertTrue(viewModel.uiState.value.guardadoExitosamente)
    }

    @Test
    fun `productosBajoStock filtra correctamente productos bajo o igual al minimo`() = runTest {
        val p1 = Producto(id = 1, codigo = "A1", nombre = "P1", categoria = "C", marca = "M", cantidad = 10, stockMinimo = 5)
        val p2 = Producto(id = 2, codigo = "A2", nombre = "P2", categoria = "C", marca = "M", cantidad = 4, stockMinimo = 5)
        val p3 = Producto(id = 3, codigo = "A3", nombre = "P3", categoria = "C", marca = "M", cantidad = 5, stockMinimo = 5)
        
        val flowProductos = MutableStateFlow(listOf(p1, p2, p3))
        every { repository.getProductos() } returns flowProductos
        
        val viewModelTest = ProductoViewModel(repository)

        val bajoStock = viewModelTest.productosBajoStock.first()

        assertEquals(2, bajoStock.size)
        assertTrue(bajoStock.contains(p2))
        assertTrue(bajoStock.contains(p3))
        assertFalse(bajoStock.contains(p1))
    }
}