package cl.duoc.tratohecho

import cl.duoc.tratohecho.data.repository.AuthRepository
import cl.duoc.tratohecho.data.sync.GestorSincronizacion
import cl.duoc.tratohecho.domain.model.Sesion
import cl.duoc.tratohecho.viewmodel.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Prueba 5: lógica de la pantalla de inicio de sesión (patrón MVVM).
// El repositorio y la sincronización se reemplazan por dobles de MockK: no se llama a la API real.
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val authRepository = mockk<AuthRepository>()
    private val gestorSincronizacion = mockk<GestorSincronizacion>(relaxed = true)
    private lateinit var viewModel: LoginViewModel

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main, que no existe en la JVM: se reemplaza por uno de prueba
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LoginViewModel(authRepository, gestorSincronizacion)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun `con datos invalidos muestra errores y no llama a la API`() {
        viewModel.onCorreoChange("correo-malo")
        viewModel.onClaveChange("123")
        viewModel.iniciarSesion()

        val estado = viewModel.estado.value
        assertNotNull(estado.errorCorreo)
        assertNotNull(estado.errorClave)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun `con credenciales correctas inicia sesion y descarga los datos`() {
        coEvery { authRepository.login("admin@andes.cl", "Trato123") } returns Result.success(mockk<Sesion>())

        viewModel.onCorreoChange("admin@andes.cl")
        viewModel.onClaveChange("Trato123")
        viewModel.iniciarSesion()

        assertTrue(viewModel.estado.value.ingresoExitoso)
        coVerify(exactly = 1) { gestorSincronizacion.sincronizarAhora(any(), any()) }
    }

    @Test
    fun `si la API rechaza la clave muestra el mensaje del servidor`() {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(Exception("Correo o clave incorrectos"))

        viewModel.onCorreoChange("admin@andes.cl")
        viewModel.onClaveChange("otraClave")
        viewModel.iniciarSesion()

        val estado = viewModel.estado.value
        assertFalse(estado.ingresoExitoso)
        assertFalse(estado.cargando)
        assertEquals("Correo o clave incorrectos", estado.errorGeneral)
    }
}
