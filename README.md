# HealthTrack

App Android para registrar hábitos de salud diarios: consumo de agua, comidas y ejercicio. Muestra un resumen del día con metas y un historial completo. Funciona sin conexión: todos los datos se guardan en el dispositivo con **Room**.

Desarrollada en **Kotlin** con **Jetpack Compose** y arquitectura **MVVM**.

## Funcionalidades

| Pantalla | Qué permite |
| --- | --- |
| **Inicio** | Resumen rápido del día y acceso a cada módulo. |
| **Agua** | Registrar cuánto se bebió (ml, con nota opcional), ver el total del día contra la meta de 2.000 ml y eliminar registros. |
| **Comidas** | Registrar el tipo de comida (desayuno, almuerzo, cena o colación), la descripción y las calorías. Opcionalmente se puede **sacar una foto** y **guardar la ubicación** donde se comió. |
| **Ejercicio** | Registrar el tipo de ejercicio, la duración, las calorías quemadas y notas. |
| **Historial** | Todos los registros de agua, comidas y ejercicio en una sola vista, con opción de eliminar. |
| **Resumen** | Progreso del día contra las metas (agua 2.000 ml, calorías 2.000 kcal, ejercicio 30 min), comidas registradas y calorías quemadas. |

Los formularios validan los datos antes de guardar (por ejemplo, la descripción de la comida es obligatoria y la duración del ejercicio debe ser mayor que 0) y avisan si el registro se guardó o falló.

## Arquitectura

```mermaid
flowchart LR
    UI["Pantallas (Jetpack Compose)"] -- "eventos" --> VM["ViewModels"]
    VM -- "StateFlow" --> UI
    VM --> REPO["HealthRepository"]
    REPO --> DAO["DAOs (Room)"]
    DAO --> DB[("SQLite local")]
    DAO -- "Flow" --> REPO
```

- **MVVM:** cada pantalla observa el estado de su ViewModel (`StateFlow`) y le envía las acciones del usuario. La lógica y las validaciones viven en el ViewModel, no en la interfaz.
- **Datos reactivos:** los DAOs devuelven `Flow`, así que la interfaz se actualiza sola cuando cambia la base de datos, sin recargar a mano.
- **Repositorio:** `HealthRepository` es el único punto de acceso a los datos y concentra las operaciones de los tres módulos.
- **Navegación:** Navigation Compose con rutas tipadas en una `sealed class` (`Screen`).
- **Base de datos:** una instancia única de Room (patrón singleton thread-safe) con tres tablas y un `TypeConverter` para el tipo de comida.

### Modelo de datos

| Tabla | Campos principales |
| --- | --- |
| `water_intake` | `amountMl`, `timestamp`, `note` |
| `meal_records` | `mealType`, `description`, `calories`, `photoUri`, `latitude`, `longitude`, `locationName`, `timestamp`, `notes` |
| `exercises` | `exerciseType`, `durationMinutes`, `caloriesBurned`, `timestamp`, `notes` |

Los totales del día (agua, calorías, minutos de ejercicio) se calculan con consultas `SUM` en SQL filtradas por rango de fechas, en vez de sumarlos en memoria.

## Cámara y ubicación

- **Foto de la comida:** se toma con la cámara del sistema (`ActivityResultContracts.TakePicture`). La imagen se guarda en el almacenamiento interno de la app y se comparte de forma segura mediante un `FileProvider`. Se muestra con **Coil**.
- **Ubicación:** se obtiene con **Fused Location Provider** (Google Play Services) y se convierte en una dirección legible con `Geocoder`. Si no hay dirección disponible, se guardan las coordenadas.
- **Permisos en tiempo de ejecución:** cámara y ubicación se piden solo cuando el usuario los necesita (Accompanist Permissions). Ambos son opcionales: la app funciona aunque se rechacen.

## Stack

| Área | Tecnologías |
| --- | --- |
| Lenguaje | Kotlin 2.0 |
| Interfaz | Jetpack Compose, Material 3, Navigation Compose |
| Arquitectura | MVVM, ViewModel, StateFlow, Coroutines, Flow |
| Persistencia | Room 2.6 (con KSP) |
| Imágenes | Coil |
| Dispositivo | Fused Location Provider, Geocoder, FileProvider, Accompanist Permissions |
| Build | Gradle (Kotlin DSL) con version catalog (`libs.versions.toml`) |

## Estructura

```
app/src/main/java/com/example/healthtrack/
├── MainActivity.kt
├── navigation/          Screen (rutas) y AppNavigation (NavHost)
├── data/
│   ├── model/           Entidades: WaterIntake, MealRecord, Exercise
│   ├── local/           AppDatabase, DAOs y Converters
│   └── repository/      HealthRepository
├── ui/
│   ├── screens/         Inicio, Agua, Comidas, Ejercicio, Historial, Resumen
│   ├── viewmodel/       Un ViewModel por módulo y SummaryViewModel
│   └── theme/           Colores, tipografía y tema
└── utils/               LocationHelper, CameraUtils, DateUtils
```

## Ejecución

Requisitos: Android Studio (versión reciente), JDK 11 o superior y un dispositivo o emulador con **Android 7.0 (API 24)** o más.

1. Clona el repositorio y ábrelo en Android Studio.
2. Espera a que Gradle sincronice las dependencias.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

Desde la terminal:

```bash
./gradlew assembleDebug     # genera el APK
./gradlew installDebug      # lo instala en el dispositivo conectado
```

Para probar la ubicación en el emulador, define una posición en *Extended controls → Location*.


## Limitaciones conocidas y mejoras propuestas

| Limitación | Mejora propuesta |
| --- | --- |
| No hay pruebas automatizadas (solo las de ejemplo de la plantilla). | Pruebas unitarias de los ViewModels con un repositorio simulado y pruebas de los DAOs con Room en memoria. |
| Cada ViewModel crea su propio repositorio. | Inyección de dependencias con Hilt. |
| Las metas diarias están fijas en el código. | Pantalla de perfil para que el usuario defina sus metas (hoy la opción "Perfil" del menú vuelve al inicio). |
| El resumen semanal está preparado en `SummaryViewModel`, pero todavía no calcula datos ni se muestra. | Completar el cálculo por día y mostrarlo en un gráfico. |
| La ubicación usa la última posición conocida, que puede no existir si el GPS no se ha usado recientemente. | Pedir una ubicación actual (`getCurrentLocation`) cuando no haya una reciente. |
| Al eliminar una comida, su foto queda en el almacenamiento interno. | Borrar el archivo junto con el registro. |
| La base de datos usa migración destructiva: un cambio de esquema borra los datos. | Definir migraciones de Room y exportar el esquema. |
| Las dependencias de CameraX están declaradas, pero la foto se toma con la cámara del sistema. | Quitar las dependencias que no se usan, o implementar una vista de cámara propia con CameraX. |

## Autor

Claudio Castillo · [GitHub](https://github.com/ClaudioCastiDev) · [LinkedIn](https://www.linkedin.com/in/claudiocastilloh)
