package cl.duoc.tratohecho.data.repository

import cl.duoc.tratohecho.data.local.dao.ParametroDao
import cl.duoc.tratohecho.data.local.entity.ParametroEntity
import cl.duoc.tratohecho.domain.model.EstadoCotizacion
import cl.duoc.tratohecho.domain.model.Moneda
import cl.duoc.tratohecho.domain.model.OpcionLista
import cl.duoc.tratohecho.domain.model.Rol
import cl.duoc.tratohecho.domain.model.TipoDescuento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Listas de los selectores (combo box). Salen de la tabla local "parametros",
// que GestorSincronizacion llena con GET /parametros. Si la API desactiva una opción, deja de aparecer.
@Singleton
class ParametroRepository @Inject constructor(
    private val parametroDao: ParametroDao
) {
    fun monedas(): Flow<List<OpcionLista<Moneda>>> = opciones(TIPO_MONEDA) { enumValueOrNull<Moneda>(it) }

    fun roles(): Flow<List<OpcionLista<Rol>>> = opciones(TIPO_ROL) { enumValueOrNull<Rol>(it) }

    fun tiposDescuento(): Flow<List<OpcionLista<TipoDescuento>>> =
        opciones(TIPO_DESCUENTO) { enumValueOrNull<TipoDescuento>(it) }

    fun estadosCotizacion(): Flow<List<OpcionLista<EstadoCotizacion>>> =
        opciones(TIPO_ESTADO) { enumValueOrNull<EstadoCotizacion>(it) }

    private fun <T> opciones(tipo: String, convertir: (String) -> T?): Flow<List<OpcionLista<T>>> =
        parametroDao.observarPorTipo(tipo).map { lista -> aOpciones(lista, convertir) }

    companion object {
        const val TIPO_MONEDA = "MONEDA"
        const val TIPO_ROL = "ROL"
        const val TIPO_DESCUENTO = "TIPO_DESCUENTO"
        const val TIPO_ESTADO = "ESTADO_COTIZACION"

        // Convierte los registros de la API en opciones. Un código que esta versión de la app
        // no conoce se ignora (así un valor nuevo en el servidor no rompe la app).
        fun <T> aOpciones(lista: List<ParametroEntity>, convertir: (String) -> T?): List<OpcionLista<T>> =
            lista.filter { it.activo }
                .sortedBy { it.orden }
                .mapNotNull { p -> convertir(p.codigo)?.let { OpcionLista(it, p.etiqueta, p.descripcion) } }

        inline fun <reified E : Enum<E>> enumValueOrNull(codigo: String): E? =
            enumValues<E>().firstOrNull { it.name == codigo }
    }
}
