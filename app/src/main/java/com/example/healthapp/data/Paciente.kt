package com.example.healthapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class Genero(val displayName: String) {
    Hombre("Hombre"),
    Mujer("Mujer"),
    Otro("Otro")
}

@Entity(tableName = "pacientes")
data class Paciente(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val edad: Int,
    val genero: Genero,
    val activo: Boolean = true
)

@Dao
interface PacienteDao {
    @Query("SELECT * FROM pacientes ORDER BY nombre ASC")
    fun getAll(): Flow<List<Paciente>>

    @Query("SELECT * FROM pacientes WHERE id = :id")
    suspend fun getById(id: Long): Paciente?

    @Query("SELECT COUNT(*) FROM pacientes")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pacientes WHERE activo = 1")
    fun getActiveCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(paciente: Paciente): Long

    @Update
    suspend fun update(paciente: Paciente)

    @Delete
    suspend fun delete(paciente: Paciente)

    @Query("UPDATE pacientes SET activo = :activo WHERE id = :id")
    suspend fun updateActivo(id: Long, activo: Boolean)
}
