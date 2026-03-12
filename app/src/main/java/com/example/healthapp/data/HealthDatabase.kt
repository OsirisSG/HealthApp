package com.example.healthapp.data

import android.content.Context
import androidx.room.*

class Converters {
    @TypeConverter
    fun fromGenero(value: Genero): String = value.name

    @TypeConverter
    fun toGenero(value: String): Genero = Genero.valueOf(value)

    @TypeConverter
    fun fromEstadoTratamiento(value: EstadoTratamiento): String = value.name

    @TypeConverter
    fun toEstadoTratamiento(value: String): EstadoTratamiento = EstadoTratamiento.valueOf(value)
}

@Database(
    entities = [Paciente::class, Cita::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun pacienteDao(): PacienteDao
    abstract fun citaDao(): CitaDao

    companion object {
        @Volatile
        private var INSTANCE: HealthDatabase? = null

        fun getDatabase(context: Context): HealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    "health_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
