package cl.duoc.tratohecho

import cl.duoc.tratohecho.data.local.dao.ParametroDao
import cl.duoc.tratohecho.data.local.entity.ParametroEntity
import cl.duoc.tratohecho.data.repository.ParametroRepository
import cl.duoc.tratohecho.domain.model.Moneda
import cl.duoc.tratohecho.domain.model.Rol
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

// Prueba 4: las opciones de los selectores (combo box) salen de lo que respondió la API.
// Se simula la base local con MockK: así se prueba solo la lógica del repositorio.
class ParametroRepositoryTest {

    private fun parametro(tipo: String, codigo: String, etiqueta: String, orden: Int, activo: Boolean = true) =
        ParametroEntity(id = "$tipo:$codigo", tipo = tipo, codigo = codigo, etiqueta = etiqueta, orden = orden, activo = activo)

    @Test
    fun `las monedas salen de la API en su orden y con sus etiquetas`() = runTest {
        val dao = mockk<ParametroDao>()
        every { dao.observarPorTipo("MONEDA") } returns flowOf(
            listOf(
                parametro("MONEDA", "UF", "Unidad de Fomento", orden = 2),
                parametro("MONEDA", "CLP", "Peso chileno", orden = 0),
                parametro("MONEDA", "USD", "Dólar", orden = 1)
            )
        )

        val monedas = ParametroRepository(dao).monedas().first()

        assertEquals(listOf(Moneda.CLP, Moneda.USD, Moneda.UF), monedas.map { it.valor })
        assertEquals("Peso chileno", monedas.first().etiqueta)
    }

    @Test
    fun `ignora codigos desconocidos y opciones desactivadas`() {
        val lista = listOf(
            parametro("ROL", "VENDEDOR", "Vendedor", orden = 0),
            parametro("ROL", "GERENTE", "Gerente", orden = 1),               // la app no lo conoce
            parametro("ROL", "SUPERVISOR", "Supervisor", orden = 2, activo = false)
        )

        val roles = ParametroRepository.aOpciones(lista) { ParametroRepository.enumValueOrNull<Rol>(it) }

        assertEquals(listOf(Rol.VENDEDOR), roles.map { it.valor })
    }

    @Test
    fun `sin datos de la API el selector queda vacio`() = runTest {
        val dao = mockk<ParametroDao>()
        every { dao.observarPorTipo(any()) } returns flowOf(emptyList())

        assertEquals(0, ParametroRepository(dao).roles().first().size)
    }
}
