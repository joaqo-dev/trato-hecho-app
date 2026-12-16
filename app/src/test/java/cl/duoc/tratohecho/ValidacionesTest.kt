package cl.duoc.tratohecho

import cl.duoc.tratohecho.utils.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Prueba 3: reglas de validación de los formularios (las usan todos los ViewModel).
// Esta prueba encontró un error real: un campo obligatorio vacío (ej: "El nombre") hacía
// que obligatorio() se llamara a sí misma sin fin y la app se cerraba (StackOverflowError).
class ValidacionesTest {

    @Test
    fun `campo obligatorio vacio devuelve el mensaje con la concordancia correcta`() {
        assertEquals("El nombre es obligatorio", Validaciones.requerido("", "El nombre"))
        assertEquals("La dirección es obligatoria", Validaciones.requerido("  ", "La dirección"))
        assertNull(Validaciones.requerido("Constructora Andes", "El nombre"))
    }

    @Test
    fun `valida el formato del correo`() {
        assertNull(Validaciones.correo("admin@andes.cl"))
        assertNotNull(Validaciones.correo("admin@andes"))
        assertNotNull(Validaciones.correo("sin-arroba.cl"))
        assertEquals("El correo es obligatorio", Validaciones.correo(""))
    }

    @Test
    fun `valida telefono chileno`() {
        assertNull(Validaciones.telefono("+56 9 1234 5678"))
        assertNotNull(Validaciones.telefono("9 1234 5678"))
        assertNotNull(Validaciones.telefono("+56 9 1234 abcd"))
    }

    @Test
    fun `el descuento debe estar entre 0 y 100 por ciento o no superar el monto`() {
        assertNull(Validaciones.descuento("", esPorcentaje = true, montoBase = 0.0))
        assertNull(Validaciones.descuento("15,5", esPorcentaje = true, montoBase = 0.0))
        assertNotNull(Validaciones.descuento("120", esPorcentaje = true, montoBase = 0.0))
        assertNotNull(Validaciones.descuento("6000", esPorcentaje = false, montoBase = 5_000.0))
        assertNotNull(Validaciones.descuento("-1", esPorcentaje = false, montoBase = 5_000.0))
    }
}
