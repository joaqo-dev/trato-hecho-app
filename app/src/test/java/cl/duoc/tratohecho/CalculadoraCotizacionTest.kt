package cl.duoc.tratohecho

import cl.duoc.tratohecho.data.local.entity.ItemCotizacionEntity
import cl.duoc.tratohecho.domain.CalculadoraCotizacion
import cl.duoc.tratohecho.domain.model.Moneda
import cl.duoc.tratohecho.domain.model.TipoDescuento
import org.junit.Assert.assertEquals
import org.junit.Test

// Prueba 1: reglas de negocio del cálculo de montos de una cotización.
// Si el cálculo falla, el cliente recibe un total equivocado: es lo más crítico de la app.
class CalculadoraCotizacionTest {

    private fun item(
        cantidad: Double,
        precio: Double,
        iva: Double = 19.0,
        descuentoTipo: TipoDescuento = TipoDescuento.PORCENTAJE,
        descuento: Double = 0.0
    ) = ItemCotizacionEntity(
        id = "i", cotizacionId = "c", productoId = null, descripcion = "Ítem", unidad = "un",
        cantidad = cantidad, precioUnitario = precio, descuentoTipo = descuentoTipo,
        descuentoValor = descuento, impuestoNombre = "IVA", impuestoPorcentaje = iva
    )

    @Test
    fun `calcula subtotal, IVA y total sin descuentos`() {
        // 2 x 10.000 = 20.000 neto; IVA 19% = 3.800; total 23.800
        val totales = CalculadoraCotizacion.calcular(listOf(item(2.0, 10_000.0)), TipoDescuento.PORCENTAJE, 0.0, Moneda.CLP)

        assertEquals(20_000.0, totales.subtotal, 0.0)
        assertEquals(20_000.0, totales.neto, 0.0)
        assertEquals(3_800.0, totales.impuestos, 0.0)
        assertEquals(23_800.0, totales.total, 0.0)
    }

    @Test
    fun `aplica descuento global en porcentaje antes del impuesto`() {
        // 100.000 - 10% = 90.000 neto; IVA 19% = 17.100; total 107.100
        val totales = CalculadoraCotizacion.calcular(listOf(item(1.0, 100_000.0)), TipoDescuento.PORCENTAJE, 10.0, Moneda.CLP)

        assertEquals(10_000.0, totales.descuentoGlobal, 0.0)
        assertEquals(90_000.0, totales.neto, 0.0)
        assertEquals(17_100.0, totales.impuestos, 0.0)
        assertEquals(107_100.0, totales.total, 0.0)
    }

    @Test
    fun `el descuento nunca supera el monto ni deja totales negativos`() {
        assertEquals(5_000.0, CalculadoraCotizacion.calcularDescuento(5_000.0, TipoDescuento.MONTO, 8_000.0), 0.0)
        assertEquals(0.0, CalculadoraCotizacion.calcularDescuento(5_000.0, TipoDescuento.MONTO, -100.0), 0.0)
    }

    @Test
    fun `redondea segun los decimales de la moneda`() {
        assertEquals(1_235.0, CalculadoraCotizacion.redondear(1_234.56, Moneda.CLP), 0.0)
        assertEquals(1_234.57, CalculadoraCotizacion.redondear(1_234.567, Moneda.USD), 0.0)
        // 95.000 CLP con dólar a 950 = 100 USD
        assertEquals(100.0, CalculadoraCotizacion.convertirDesdeClp(95_000.0, Moneda.USD, 950.0), 0.0)
    }
}
