package cl.duoc.tratohecho.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import cl.duoc.tratohecho.data.local.entity.ParametroEntity
import kotlinx.coroutines.flow.Flow

// Opciones de las listas de selección descargadas de la API
@Dao
interface ParametroDao {

    @Query("SELECT * FROM parametros WHERE tipo = :tipo AND activo = 1 ORDER BY orden")
    fun observarPorTipo(tipo: String): Flow<List<ParametroEntity>>

    @Query("DELETE FROM parametros")
    suspend fun eliminarTodos()

    @Insert
    suspend fun insertar(parametros: List<ParametroEntity>)

    // Reemplaza las opciones con lo que viene de la API
    @Transaction
    suspend fun reemplazarTodos(parametros: List<ParametroEntity>) {
        eliminarTodos()
        insertar(parametros)
    }
}
