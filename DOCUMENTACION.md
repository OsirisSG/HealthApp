# 🫀 HealthApp — Documentación del Proyecto

## Descripción General

**HealthApp** es una aplicación Android nativa construida con **Kotlin** y **Jetpack Compose** que permite gestionar pacientes, citas médicas y reportes clínicos. Su diseño visual está centrado en **glassmorfismo**, **neumorfismo sutil** y una estética premium con bordes extremadamente redondeados.

---

## Stack Técnico

| Tecnología | Uso |
|---|---|
| **Kotlin** | Lenguaje principal |
| **Jetpack Compose** | UI declarativa |
| **Material 3** | Sistema de diseño base |
| **Room (SQLite)** | Persistencia local de datos |
| **Navigation Compose** | Navegación entre pantallas |
| **KSP** | Procesamiento de anotaciones para Room |

### Versiones clave (ver `gradle/libs.versions.toml`)

- AGP: `8.13.2`
- Kotlin: `2.0.21`
- Compose BOM: `2024.11.00`
- Room: `2.6.1`
- Navigation Compose: `2.8.4`
- compileSdk / targetSdk: `36`
- minSdk: `31`

---

## Estructura del Proyecto

```
app/src/main/java/com/example/healthapp/
├── HealthApp.kt                          # Application class (singleton de Room)
├── MainActivity.kt                       # Entry point, setContent con Compose
├── data/
│   ├── Paciente.kt                       # Entity + DAO de Paciente
│   ├── Cita.kt                           # Entity + DAO de Cita + CitaConPaciente
│   └── HealthDatabase.kt                 # Room Database + TypeConverters
├── viewmodel/
│   └── HealthViewModel.kt                # Lógica de negocio, CRUD, seed de datos
├── ui/
│   ├── theme/
│   │   └── Theme.kt                      # Paleta, tipografía, formas, tema Compose
│   ├── components/
│   │   ├── Components.kt                 # GlassCard, NeuCard, StatusPill, AvatarPlaceholder
│   │   └── HeartVisualization.kt         # Corazón Canvas animado + etiquetas flotantes + WaveChart
│   ├── navigation/
│   │   └── AppNavigation.kt              # NavHost + Bottom navigation glass flotante
│   └── screens/
│       ├── DashboardScreen.kt            # Pantalla principal con métricas y corazón
│       ├── PacientesScreen.kt            # CRUD de pacientes con diálogos
│       ├── CitasScreen.kt                # Gestión de citas + vista detalle
│       └── ReportesScreen.kt             # Tabla de reportes Pacientes vs Tratamientos
```

---

## Modelo de Datos

### Paciente

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` (auto) | Identificador único |
| `nombre` | `String` | Nombre completo |
| `edad` | `Int` | Edad en años |
| `genero` | `Enum` | `Hombre`, `Mujer`, `Otro` |
| `activo` | `Boolean` | Estado activo calculado automáticamente |

### Cita

| Campo | Tipo | Descripción |
|---|---|---|
| `id` | `Long` (auto) | Identificador único |
| `pacienteId` | `Long` (FK) | Referencia al paciente |
| `fecha` | `Long` | Timestamp de la cita |
| `tratamientoNombre` | `String` | Especialidad (Cardiología, Neurología, etc.) |
| `estadoTratamiento` | `Enum` | `Inicio`, `Proceso`, `Finalizado` |
| `duracion` | `String` | Duración estimada (ej: "30m", "1h") |
| `costo` | `Double` | Costo de la cita |
| `tipoCita` | `String` | Tipo: "Consulta", "Chequeo", "Consulta Inicial" |

### Relación

- `Cita` → `Paciente`: Many-to-One con `ForeignKey` y `CASCADE` en eliminación.
- `CitaConPaciente`: Data class con `@Embedded` + `@Relation` para queries relacionales.

---

## Lógica de Seguimiento (Regla de Negocio)

La propiedad `paciente.activo` se **calcula automáticamente** basándose en las citas del paciente:

```
SI alguna cita tiene estado "Inicio" o "Proceso" → paciente.activo = true
SI todas las citas están en "Finalizado" (o no tiene citas) → paciente.activo = false
```

Esta lógica se ejecuta en `HealthViewModel.updatePacienteActivo()` cada vez que:
- Se crea una nueva cita
- Se cambia el estado de un tratamiento
- Se elimina una cita

---

## Guía de Estilo Visual

### Paleta de Colores

| Color | Hex | Uso |
|---|---|---|
| Bone (fondo) | `#F2F1EB` | Fondo general de la app |
| Electric Blue | `#2563EB` | Botones, acciones, estados activos |
| Electric Light | `#60A5FA` | Acentos secundarios |
| Coral | `#F87171` | Temas cardíacos, alertas |
| Success Green | `#22C55E` | Procesos finalizados, checks, activos |
| Text Primary | `#1A1A2E` | Títulos y texto principal |
| Text Secondary | `#64748B` | Texto descriptivo |
| Text Light | `#94A3B8` | Labels y texto terciario |

### Componentes Visuales

| Componente | Descripción |
|---|---|
| **GlassCard** | Tarjeta translúcida (`alpha = 0.65`) con borde blanco semi-transparente y sombra |
| **NeuCard** | Tarjeta blanca con sombras neumórficas bidireccionales |
| **ElevatedGlassCard** | Tarjeta elevada con sombra pronunciada |
| **StatusPill** | Indicador "Activo" (verde con glow) / "Inactivo" (gris neutro) |
| **EstadoPill** | Pill interactiva para cambiar estado de tratamiento |
| **AvatarPlaceholder** | Círculo con iniciales y color basado en hash del nombre |
| **HeartVisualization** | Corazón dibujado con Canvas, animación de latido, etiquetas flotantes tipo glass |
| **WaveChart** | Gráfico de ondas decorativo animado |
| **FloatingGlassLabel** | Etiqueta flotante con efecto glass para datos en tiempo real |

### Principios de Diseño

- **Bordes redondeados**: Radio de `24dp` a `32dp` en tarjetas, `999dp` en pills
- **Tipografía**: Sans-serif geométrica (Roboto/Inter), jerarquía clara con pesos Bold → Light
- **Espaciado generoso**: Padding de `20dp` en tarjetas, gaps de `14-20dp` entre elementos
- **Transiciones suaves**: `animateColorAsState`, `AnimatedVisibility` con `fadeIn`/`expandVertically`
- **Toda la interfaz en español**

---

## Pantallas

### 1. Dashboard (`DashboardScreen`)

- Header con saludo y campana de notificaciones
- Banner azul "Estado de Salud" con botón "Comenzar" (dismissable)
- **Visualización del corazón** con etiquetas flotantes animadas (Ritmo Cardíaco, Presión, Hemoglobina)
- 3 tarjetas de métricas:
  - **Procesos Iniciados**: Tarjeta azul sólida con contador
  - **En Curso**: Tarjeta glass con gráfico de ondas
  - **Finalizados**: Tarjeta neumórfica con check verde
- Tarjetas de condición (Ritmo Cardíaco, Presión Arterial, Hemoglobina)
- Mensaje de estado físico con conteo de pacientes activos

### 2. Pacientes (`PacientesScreen`)

- Lista scrollable de pacientes como cards horizontales
- Cada card muestra: avatar, nombre, edad, género y pill de estado
- Tap para revelar acciones (editar/eliminar) con animación
- FAB azul para agregar nuevo paciente
- Diálogo modal con inputs redondeados y pills de género

### 3. Citas (`CitasScreen`)

- Lista de citas con información del paciente
- Cada cita muestra: avatar, nombre, fecha, tratamiento, estado, costo
- Pills interactivas para cambiar estado en línea (Inicio → Proceso → Finalizado)
- Vista detalle expandible replicando el diseño de la imagen de referencia:
  - Sección "Reservar visita" con ubicación y tipo de cita
  - Tarjeta glass con fecha y confirmación
  - Tarjeta azul "Tipo de visita" con duración
  - Info del doctor especialista
- FAB para nueva cita con formulario completo (selector de paciente, pills de tratamiento, tipo, duración, costo)

### 4. Reportes (`ReportesScreen`)

- 6 chips de resumen: Total Pacientes, Activos, Inactivos, Inicio, En Proceso, Finalizados
- Tabla "Pacientes vs. Tratamientos" con:
  - Header azul
  - Filas con fondos alternos suaves
  - Columnas: Paciente (avatar + nombre), Tratamiento, Estado (pill coloreada), Costo

---

## Navegación

Barra de navegación inferior tipo **glass flotante**:
- Forma redondeada (`28dp`)
- Fondo blanco semi-transparente (`0.92 alpha`)
- Sombra elevada
- 4 destinos: Inicio, Pacientes, Citas, Reportes
- Animación de color en el ítem seleccionado

---

## Datos de Demo

Al primer inicio, la app puebla automáticamente la base de datos con:

**5 Pacientes:**
1. Carlos Martínez (45, Hombre) — Activo
2. María González (32, Mujer) — Activo
3. Ana López (28, Mujer) — Inactivo (tratamiento finalizado)
4. Roberto Silva (55, Hombre) — Activo
5. Elena Rodríguez (42, Mujer) — Inactivo (tratamiento finalizado)

**5 Citas con tratamientos variados:**
- Cardiología (En Proceso), Hepatología (Inicio), Neurología (Finalizado), Traumatología (Inicio), Dermatología (Finalizado)

---

## Capturas de Pantalla

A continuación se muestran capturas de la aplicación en funcionamiento, organizadas por pantalla.

### Dashboard — Parte Superior

![Dashboard Superior](gradle/Imagenes/01_dashboard_superior.png)

Pantalla principal de la aplicación (**DashboardScreen**). Se aprecia el saludo "Hola, Doctor 👋" con el icono de notificaciones, el banner azul "Estado de Salud" con el botón "Comenzar", la **visualización animada del corazón** con sus etiquetas flotantes tipo glass (Ritmo Cardíaco, Presión Arterial, Hemoglobina) y las tres tarjetas de métricas: **Procesos Iniciados** (azul sólido), **En Curso** (glass con gráfico de ondas) y **Finalizados** (neumórfica con check verde).

---

### Dashboard — Parte Inferior

![Dashboard Inferior](gradle/Imagenes/02_dashboard_inferior.png)

Continuación del Dashboard al hacer scroll. Muestra la sección **"Tu Condición"** con las tarjetas de Ritmo Cardíaco, Presión Arterial y Hemoglobina (cada una con su icono, valor y badge "Ahora"), junto con el mensaje de estado físico y el conteo de pacientes activos. En la parte inferior se observa la **barra de navegación glass flotante** con los 4 destinos: Inicio, Pacientes, Citas y Reportes.

---

### Pacientes

![Pacientes](gradle/Imagenes/03_pacientes.png)

Pantalla de **gestión de pacientes** (**PacientesScreen**). Muestra la lista scrollable de pacientes como tarjetas horizontales, cada una con: avatar circular con iniciales, nombre completo, edad, género y la pill de estado (verde "Activo" o gris "Inactivo"). Se puede observar la interacción al tocar una tarjeta que revela las acciones de editar y eliminar. El FAB azul en la esquina inferior derecha permite agregar nuevos pacientes.

---

### Citas

![Citas](gradle/Imagenes/04_citas.png)

Pantalla de **gestión de citas** (**CitasScreen**). Muestra la lista de citas médicas con la información de cada paciente: avatar, nombre, fecha y hora, nombre del tratamiento, badge de estado y costo. Se aprecian las **pills interactivas de estado** (Inicio, Proceso, Finalizado) que permiten cambiar el estado del tratamiento directamente desde la tarjeta. El header indica "Gestión de Citas" con el conteo total.

---

### Detalle de Cita

![Detalle de Cita](gradle/Imagenes/05_detalle_cita.png)

**Vista detalle expandible** de una cita seleccionada. Muestra la sección "Reservar visita" con la ubicación y el tipo de cita, la tarjeta glass con la fecha y confirmación, la tarjeta azul "Tipo de visita" con la duración estimada y la información del doctor especialista. Este panel se despliega al seleccionar una cita de la lista.

---

### Reportes

![Reportes](gradle/Imagenes/06_reportes.png)

Pantalla de **reportes y estadísticas** (**ReportesScreen**). Muestra los 6 chips de resumen (Total Pacientes, Activos, Inactivos, Inicio, En Proceso, Finalizados) y la tabla **"Pacientes vs. Tratamientos"** con header azul, filas con fondos alternos y columnas de Paciente (avatar + nombre), Tratamiento, Estado (pill coloreada) y Costo.

---

## Cómo Compilar

```bash
cd /Volumes/Osiris/HealthApp
chmod +x gradlew
./gradlew assembleDebug
```

El APK resultante se encuentra en:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Requisitos del Entorno

- **JDK**: 11+
- **Android SDK**: Platform 36 instalado
- **Gradle**: 8.13 (incluido via wrapper)
- **Android Studio**: Recomendado Ladybug o superior para soporte completo de Compose
