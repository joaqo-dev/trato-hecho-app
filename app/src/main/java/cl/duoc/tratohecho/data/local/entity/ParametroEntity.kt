package cl.duoc.tratohecho.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Opción de una lista de selección (moneda, rol, tipo de descuento, estado).
// Viene de GET /parametros: la app no tiene estas listas escritas en el código.
// tipo agrupa la lista, codigo es el valor que entiende la app y etiqueta es lo que ve el usuario.
@Entity(tableName = "parametros")
data class ParametroEntity(
    @PrimaryKey val id: String,
    val tipo: String,
    val codigo: String,
    val etiqueta: String,
    val descripcion: String = "",
    val orden: Int = 0,
    val activo: Boolean = true
)
