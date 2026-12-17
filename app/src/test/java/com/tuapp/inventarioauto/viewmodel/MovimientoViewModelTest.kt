package com.tuapp.inventarioauto.viewmodel

import com.tuapp.inventarioauto.model.data.Movimiento
import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.model.repository.MovimientoRepository
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovimientoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var movimientoRepository: MovimientoRepository
    private lateinit var productoRepository: ProductoRepository
    private lateinit var viewModel: MovimientoViewModel

    @Before
    fun setUp() {
        movimientoRepository = mockk(relaxed = true)
        productoRepository = mockk(relaxed = true)
        viewModel = MovimientoViewModel(movimientoRepository, productoRepository)
    }

    @Test
    fun `cargarMovimientosPorProducto expone la lista en el state flow`() = runTest {
        val mockLista = listOf(
            Movimiento(id = 1, productoId = 99, tipo = "Ingreso", cantidad = 10, fecha = "10/10/2026", motivo = "")
        )
        every { movimientoRepository.getMovimientosPorProducto(99) } returns MutableStateFlow(mockLista)

        viewModel.cargarMovimientosPorProducto(99)
        
        val state = viewModel.movimientos.first()
        assertEquals(1, state.size)
        assertEquals("Ingreso", state[0].tipo)
    }

    @Test
    fun `registrarMovimiento tipo Ingreso suma al stock del producto`() = runTest {
        val producto = Producto(id = 99, codigo = "ABC", nombre = "Test", categoria = "Test", marca = "Test", cantidad = 5, stockMinimo = 2)
        
        every { movimientoRepository.getMovimientosPorProducto(99) } returns MutableStateFlow(emptyList())

        viewModel.registrarMovimiento(producto, "Ingreso por Compra", 10, "Factura 123")
        
        coVerify { productoRepository.updateProducto(match { it.cantidad == 15 }) }
        coVerify { movimientoRepository.insertMovimiento(match { it.cantidad == 10 && it.productoId == 99 }) }
    }

    @Test
    fun `registrarMovimiento tipo Salida resta del stock del producto`() = runTest {
        val producto = Producto(id = 99, codigo = "ABC", nombre = "Test", categoria = "Test", marca = "Test", cantidad = 10, stockMinimo = 2)
        
        every { movimientoRepository.getMovimientosPorProducto(99) } returns MutableStateFlow(emptyList())

        viewModel.registrarMovimiento(producto, "Venta al cliente", 3, "Salida")
        
        coVerify { productoRepository.updateProducto(match { it.cantidad == 7 }) }
        coVerify { movimientoRepository.insertMovimiento(match { it.cantidad == 3 && it.tipo == "Venta al cliente" }) }
    }

    @Test
    fun `registrarMovimiento tipo Salida que excede stock aborta sin guardar`() = runTest {
        val producto = Producto(id = 99, codigo = "ABC", nombre = "Test", categoria = "Test", marca = "Test", cantidad = 10, stockMinimo = 2)
        
        viewModel.registrarMovimiento(producto, "Consumo", 15, "Exceso")
        
        coVerify(exactly = 0) { productoRepository.updateProducto(any()) }
        coVerify(exactly = 0) { movimientoRepository.insertMovimiento(any()) }
    }
}