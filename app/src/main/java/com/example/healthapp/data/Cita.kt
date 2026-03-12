package com.example.healthapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class EstadoTratamiento(val displayName: String) {
    Inicio("Inicio"),
    Proceso("En Proceso"),
    Finalizado("Finalizado")
}

@Entity(
    tableName = "citas",
    foreignKeys = [ForeignKey(
        entity = Paciente::class,
        parentColumns = ["id"],
        childColumns = ["pacienteId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["pacienteId"])]
)
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pacienteId: Long,
    val fecha: Long,
    val tratamientoNombre: String,
    val estadoTratamiento: EstadoTratamiento = EstadoTratamiento.Inicio,
    val duracion: String = "30m",
    val costo: Double = 0.0,
    val tipoCita: String = "Consulta"
)

data class CitaConPaciente(
    @Embedded val cita: Cita,
    @Relation(
        parentColumn = "pacienteId",
        entityColumn = "id"
    )
    val paciente: Paciente
)

@Dao
interface CitaDao {
    @Transaction
    @Query("SELECT * FROM citas ORDER BY fecha DESC")
    fun getAllWithPaciente(): Flow<List<CitaConPaciente>>

    @Query("SELECT * FROM citas ORDER BY fecha DESC")
    fun getAll(): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE pacienteId = :pacienteId ORDER BY fecha DESC")
    fun getByPaciente(pacienteId: Long): Flow<List<Cita>>

    @Query("SELECT COUNT(*) FROM citas WHERE estadoTratamiento = :estado")
    fun getCountByEstado(estado: EstadoTratamiento): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cita: Cita): Long

    @Update
    suspend fun update(cita: Cita)

    @Delete
    suspend fun delete(cita: Cita)
}
