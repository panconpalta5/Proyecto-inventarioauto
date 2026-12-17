package com.tuapp.inventarioauto.viewmodel

import com.tuapp.inventarioauto.model.data.Usuario
import com.tuapp.inventarioauto.model.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: UsuarioRepository
    private lateinit var viewModel: UsuarioViewModel

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        viewModel = UsuarioViewModel(repository)
    }

    @Test
    fun `login con credenciales validas actualiza usuarioActual y ejecuta onSuccess`() = runTest {
        val mockUser = Usuario(id = 1, usuario = "admin", contrasena = "admin", rol = "admin")
        coEvery { repository.login("admin", "admin") } returns mockUser
        
        var successCalled = false
        var errorCalled = false
        
        viewModel.login(
            usuario = "admin",
            contrasena = "admin",
            onSuccess = { successCalled = true },
            onError = { errorCalled = true }
        )
        
        val userActivo = viewModel.usuarioActual.first()
        assertEquals(mockUser, userActivo)
        assertTrue(successCalled)
        assertFalse(errorCalled)
    }

    @Test
    fun `login con credenciales invalidas ejecuta onError y mantiene usuarioActual nulo`() = runTest {
        coEvery { repository.login(any(), any()) } returns null
        
        var successCalled = false
        var errorCalled = false
        
        viewModel.login(
            usuario = "admin",
            contrasena = "mal_pass",
            onSuccess = { successCalled = true },
            onError = { errorCalled = true }
        )
        
        val userActivo = viewModel.usuarioActual.first()
        assertNull(userActivo)
        assertFalse(successCalled)
        assertTrue(errorCalled)
    }

    @Test
    fun `registrarOperador llama a registrarUsuario del repositorio con rol fijo`() = runTest {
        viewModel.registrarOperador("nuevo_operador", "12345")
        
        coVerify(exactly = 1) { 
            repository.registrarUsuario(match { 
                it.usuario == "nuevo_operador" && 
                it.contrasena == "12345" && 
                it.rol == "operador" 
            }) 
        }
    }
}