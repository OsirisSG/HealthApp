package com.example.healthapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.HealthApp
import com.example.healthapp.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as HealthApp).database
    private val pacienteDao = database.pacienteDao()
    private val citaDao = database.citaDao()

    // --- Pacientes ---
    val pacientes: StateFlow<List<Paciente>> = pacienteDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPacientes: StateFlow<Int> = pacienteDao.getCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pacientesActivos: StateFlow<Int> = pacienteDao.getActiveCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Citas ---
    val citasConPaciente: StateFlow<List<CitaConPaciente>> = citaDao.getAllWithPaciente()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val citas: StateFlow<List<Cita>> = citaDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Contadores por estado
    val citasInicio: StateFlow<Int> = citaDao.getCountByEstado(EstadoTratamiento.Inicio)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val citasProceso: StateFlow<Int> = citaDao.getCountByEstado(EstadoTratamiento.Proceso)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val citasFinalizado: StateFlow<Int> = citaDao.getCountByEstado(EstadoTratamiento.Finalizado)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- CRUD Pacientes ---
    fun insertPaciente(nombre: String, edad: Int, genero: Genero) {
        viewModelScope.launch {
            pacienteDao.insert(Paciente(nombre = nombre, edad = edad, genero = genero))
        }
    }

    fun updatePaciente(paciente: Paciente) {
        viewModelScope.launch {
            pacienteDao.update(paciente)
        }
    }

    fun deletePaciente(paciente: Paciente) {
        viewModelScope.launch {
            pacienteDao.delete(paciente)
        }
    }

    // --- CRUD Citas ---
    fun insertCita(
        pacienteId: Long,
        fecha: Long,
        tratamiento: String,
        duracion: String = "30m",
        costo: Double = 0.0,
        tipoCita: String = "Consulta"
    ) {
        viewModelScope.launch {
            citaDao.insert(
                Cita(
                    pacienteId = pacienteId,
                    fecha = fecha,
                    tratamientoNombre = tratamiento,
                    duracion = duracion,
                    costo = costo,
                    tipoCita = tipoCita
                )
            )
            pacienteDao.updateActivo(pacienteId, true)
        }
    }

    fun updateEstadoTratamiento(cita: Cita, nuevoEstado: EstadoTratamiento) {
        viewModelScope.launch {
            val citaActualizada = cita.copy(estadoTratamiento = nuevoEstado)
            citaDao.update(citaActualizada)
            updatePacienteActivo(cita.pacienteId)
        }
    }

    fun deleteCita(cita: Cita) {
        viewModelScope.launch {
            citaDao.delete(cita)
            updatePacienteActivo(cita.pacienteId)
        }
    }

    private suspend fun updatePacienteActivo(pacienteId: Long) {
        val citasList = citaDao.getByPaciente(pacienteId).first()
        val tieneActivos = citasList.any {
            it.estadoTratamiento == EstadoTratamiento.Inicio ||
                    it.estadoTratamiento == EstadoTratamiento.Proceso
        }
        pacienteDao.updateActivo(pacienteId, tieneActivos)
    }

    // --- Datos de demo ---
    fun seedDataIfEmpty() {
        viewModelScope.launch {
            val count = pacienteDao.getAll().first()
            if (count.isEmpty()) {
                val p1 = pacienteDao.insert(Paciente(nombre = "Carlos Martínez", edad = 45, genero = Genero.Hombre))
                val p2 = pacienteDao.insert(Paciente(nombre = "María González", edad = 32, genero = Genero.Mujer))
                val p3 = pacienteDao.insert(Paciente(nombre = "Ana López", edad = 28, genero = Genero.Mujer))
                val p4 = pacienteDao.insert(Paciente(nombre = "Roberto Silva", edad = 55, genero = Genero.Hombre))
                val p5 = pacienteDao.insert(Paciente(nombre = "Elena Rodríguez", edad = 42, genero = Genero.Mujer, activo = false))

                val now = System.currentTimeMillis()
                val day = 86_400_000L

                citaDao.insert(Cita(pacienteId = p1, fecha = now + day, tratamientoNombre = "Cardiología", estadoTratamiento = EstadoTratamiento.Proceso, duracion = "1h", costo = 250.0, tipoCita = "Consulta"))
                citaDao.insert(Cita(pacienteId = p2, fecha = now + 2 * day, tratamientoNombre = "Hepatología", estadoTratamiento = EstadoTratamiento.Inicio, duracion = "30m", costo = 180.0, tipoCita = "Chequeo"))
                citaDao.insert(Cita(pacienteId = p3, fecha = now - day, tratamientoNombre = "Neurología", estadoTratamiento = EstadoTratamiento.Finalizado, duracion = "45m", costo = 200.0, tipoCita = "Consulta"))
                citaDao.insert(Cita(pacienteId = p4, fecha = now + 3 * day, tratamientoNombre = "Traumatología", estadoTratamiento = EstadoTratamiento.Inicio, duracion = "1h", costo = 300.0, tipoCita = "Consulta Inicial"))
                citaDao.insert(Cita(pacienteId = p5, fecha = now - 5 * day, tratamientoNombre = "Dermatología", estadoTratamiento = EstadoTratamiento.Finalizado, duracion = "30m", costo = 150.0, tipoCita = "Chequeo"))

                updatePacienteActivo(p3)
                updatePacienteActivo(p5)
            }
        }
    }
}
