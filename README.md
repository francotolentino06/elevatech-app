# ElevaTech: app Android del técnico

App Android para el técnico de campo de ElevaTech. Permite iniciar sesión, ver las órdenes de trabajo aunque no haya internet, registrar la inspección de un equipo con un checklist y guardar ese trabajo en el celular como borrador que se puede editar o borrar.

Rama de integración con la API en Azure. Proyecto de estudiante: Kotlin, vistas XML con ViewBinding, Material 3, SQLite con `SQLiteOpenHelper` y Retrofit con `enqueue` y `Callback`.

## Qué incluye

| Funcionalidad | Estado |
|---|---|
| Login contra la API (`POST /api/login`) | Incluido |
| Lista de órdenes con tarjeta personalizada y búsqueda | Incluido |
| Actualizar órdenes (`GET /api/ordenes/tecnico/{idTecnico}`) | Incluido |
| Detalle de la orden | Incluido |
| Formulario de inspección con checklist, guardado en SQLite | Incluido |
| Borradores: listar, editar y borrar | Incluido |
| Fotos de evidencia | Cámara, galería, almacenamiento privado y envío Base64 |
| Sincronización con el servidor | Cola FIFO, botón manual y JobScheduler con red/reintento |

## Requisitos

| Herramienta | Versión |
|---|---|
| Android Studio | Una versión reciente que soporte Android Gradle Plugin 9.4.1 |
| JDK | El que trae Android Studio (carpeta `jbr`), versión 25 |
| Android SDK | Plataforma `android-37` (se instala desde el SDK Manager de Android Studio) |
| Gradle | 9.6.0. No hay que instalarlo: lo descarga el wrapper (`gradlew`) |
| Celular o emulador | Android 7.0 (API 24) o superior |
| Conectividad a internet | Requerida para autenticar, descargar órdenes y sincronizar inspecciones con la API en Azure |

## Dependencias

No hay que instalarlas a mano: Gradle las descarga la primera vez que se compila (hace falta internet). Están declaradas en `app/build.gradle.kts` y `gradle/libs.versions.toml`.

| Librería | Versión | Para qué |
|---|---|---|
| androidx core-ktx | 1.19.1 | Utilidades de Android |
| androidx appcompat | 1.8.0 | Activities compatibles |
| androidx activity-ktx | 1.13.0 | Activities |
| androidx fragment | 1.9.1 | Fragments |
| androidx constraintlayout | 2.2.2 | Diseño de pantallas |
| androidx recyclerview | 1.4.0 | Listas |
| androidx cardview | 1.0.0 | Tarjetas de las listas |
| androidx navigation (fragment-ktx, ui-ktx) | 2.10.2 | Incluidas, sin uso |
| Material Components | 1.14.0 | Tema y componentes Material 3 |
| Glide | 5.0.9 | Imágenes (se usará con las fotos) |
| Retrofit + converter-gson | 3.0.0 | Llamadas a la API |
| JUnit | 4.13.2 | Pruebas unitarias |

## Instalación

1. Clonar el repositorio:

   ```bash
   git clone [https://github.com/francotolentino06/elevatech-app.git](https://github.com/francotolentino06/elevatech-app.git)
   cd elevatech-app