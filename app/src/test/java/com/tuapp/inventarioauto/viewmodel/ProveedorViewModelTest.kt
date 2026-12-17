package com.tuapp.inventarioauto.viewmodel

import com.tuapp.inventarioauto.model.data.Proveedor
import com.tuapp.inventarioauto.model.repository.ProveedorRepository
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
class ProveedorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProveedorRepository
    private lateinit var viewModel: ProveedorViewModel

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        
        every { repository.getProveedores() } returns MutableStateFlow(emptyList())
        
        viewModel = ProveedorViewModel(repository)
    }

    @Test
    fun `init llama a fetchProveedores y carga la lista`() = runTest {
        val mockLista = listOf(Proveedor(id = 1, codigo = "PROV-1", nombreComercial = "Bosch", correo = "c@b.com", telefono = "123", categoriasSuministradas = "Motor"))
        every { repository.getProveedores() } returns MutableStateFlow(mockLista)
        
        val viewModelInit = ProveedorViewModel(repository)
        
        val proveedoresState = viewModelInit.proveedores.first()
        assertEquals(1, proveedoresState.size)
        assertEquals("PROV-1", proveedoresState[0].codigo)
    }

    @Test
    fun `guardarProveedor inserta nuevo registro y vuelve a consultar la lista`() = runTest {
        viewModel.guardarProveedor(
            codigo = "TEST",
            nombre = "Distribuidora TEST",
            correo = "test@correo.cl",
            telefono = "12345678",
            categorias = "Filtros"
        )
        
        coVerify(exactly = 1) { 
            repository.insertProveedor(match { 
                it.codigo == "TEST" && 
                it.nombreComercial == "Distribuidora TEST" && 
                it.categoriasSuministradas == "Filtros" 
            }) 
        }
    }
}