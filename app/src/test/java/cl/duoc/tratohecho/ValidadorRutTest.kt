package cl.duoc.tratohecho

import cl.duoc.tratohecho.utils.ValidadorRut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Prueba 2: validación del RUT chileno con el algoritmo módulo 11.
// Evita guardar clientes con un RUT mal escrito (la cotización saldría con datos erróneos).
class ValidadorRutTest {

    @Test
    fun `acepta RUT validos con o sin puntos y guion`() {
        assertTrue(ValidadorRut.esValido("11.111.111-1"))
        assertTrue(ValidadorRut.esValido("111111111"))
        assertTrue(ValidadorRut.esValido("76.123.456-0"))
    }

    @Test
    fun `rechaza RUT con digito verificador incorrecto o mal formado`() {
        assertFalse(ValidadorRut.esValido("11.111.111-2"))
        assertFalse(ValidadorRut.esValido("12AB5678-9"))
        assertFalse(ValidadorRut.esValido("1-9"))
        assertFalse(ValidadorRut.esValido(""))
    }

    @Test
    fun `calcula el digito verificador incluido K y 0`() {
        assertEquals("K", ValidadorRut.calcularDigitoVerificador("10000013"))
        assertEquals("0", ValidadorRut.calcularDigitoVerificador("76123456"))
    }

    @Test
    fun `formatea el RUT con puntos y guion`() {
        assertEquals("76.123.456-0", ValidadorRut.formatear("761234560"))
    }
}
