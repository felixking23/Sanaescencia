# Centro Integrativo Sanaesencia - MVP

Solución móvil desarrollada para nuestro cliente, el Centro Integrativo Sanaesencia. La aplicación centraliza la trazabilidad de usuarios, la gestión de sesiones y el catálogo de prestaciones integrativas.

## Integrantes
- Tomás Octavio Acuña Maldonado
- Felipe Andrés Olguín Medina

## Arquitectura y Tecnologías
* **Lenguaje:** Kotlin
* **Diseño UI:** Jetpack Compose con Material Design 3
* **Patrón de Arquitectura:** MVVM (Model-View-ViewModel)
* **Persistencia Local:** Room Database con SQLite
* **Consumo de APIs y Red:** Retrofit 2.11.0 + Gson Converter + Kotlin Coroutines
* **Componentes Reactivos:** Manejo de estados mediante `StateFlow`, `mutableStateOf` y flujos asíncronos desacoplados de la interfaz visual.
* **Pruebas Unitarias:** JUnit 4, MockK 1.13.12 y `kotlinx-coroutines-test`

## Funcionalidades Principales

### Módulo de Gestión de Cuentas y Roles
* **Autenticación y Control de Roles:** Interfaces reactivas para inicio de sesión y registro segregando flujos para roles `PACIENTE`, `TERAPEUTA` y `ADMINISTRACION`.
* **Modo Demo Integrado:** Acceso rápido en la pantalla principal para facilitar la evaluación directa de cada rol por parte del docente.
* **Uso de Recursos Nativos:** Integración mediante Intents explícitos e implícitos para llamadas de soporte técnico y geolocalización por GPS redirigida a Google Maps hacia la sucursal física en Los Vilos (Caupolicán 220).

### Módulo de Agendamiento de Horas y Catálogo
* **Agendamiento Clínico (Paciente / Terapeuta / Admin):** Gestión de horarios disponibles por terapeuta, días laborales y reserva/administración de sesiones en boxes clínicos.
* **Catálogo Unificado de Prestaciones:** Interfaz gráfica optimizada para el rol `PACIENTE` que consolida la oferta de terapias clínicas (Psicología, Fonoaudiología, Terapia Ocupacional) e insumos naturales de bienestar de la línea propia Sanaesencia.
* **Buscador y Filtros Dinámicos (`LazyRow`):** Motor de búsqueda predictiva por texto y chips de filtrado categórico por tipo de producto/servicio.

### Módulo de Administración y API Externa
* **Panel de Comunicados y Noticias:** Integrado dentro del dashboard del rol `ADMINISTRACION`, consume de forma asíncrona una API externa mediante Retrofit para visualizar comunicados informativos con estado de carga reactivo (`StateFlow`).

## Endpoints Utilizados

### API Externa (Consumo Público con Retrofit)
* **Base URL:** `https://typicode.com`
* `GET /posts`: Obtiene el listado completo de publicaciones/comunicados externos deserializados mediante Gson hacia el modelo `Post`.

### Microservicios Backend (Spring Boot)
*(Completar con la URL base y rutas exactas levantadas en Spring Boot)*
* **Base URL:** `http://10.0.2`
* `GET /api/...`: Listado de registros.
* `POST /api/...`: Creación de nuevo registro.
* `PUT /api/.../{id}`: Actualización de registro existente.
* `DELETE /api/.../{id}`: Eliminación de registro.

## Pruebas Unitarias y Cobertura
Se implementaron **25 pruebas unitarias** sobre las capas de negocio y acceso a datos (`PostRepositoryTest`, `PostViewModelTest`, `SanaesenciaRepositoryTest`, `SanaesenciaViewModelTest`), superando el umbral exigido del **80% de cobertura lógica**:
* **Paquete `repository`:** 98% de cobertura de líneas.
* **Paquete `viewmodel`:** 81% de cobertura de líneas.

## Pasos para Ejecutar el Proyecto
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/felixking23/Sanaescencia
   ```
2. Abrir el proyecto en **Android Studio** (Ladybug / Meerkat o superior) y esperar a que **Gradle** sincronice todas las dependencias.
3. *(Opcional)* Iniciar el servidor local de microservicios en **Spring Boot** en el puerto `8080`.
4. Seleccionar un emulador Android (API 24+) o dispositivo físico con conexión a internet y presionar **Run (`▶️`)**.
5. Para ejecutar las pruebas unitarias con reporte de cobertura, hacer clic derecho sobre `app/src/test/java/com/example/sanaescencia` y seleccionar **Run 'Tests in 'sanaescencia'' with Coverage**.

## Evidencia de Firma Digital (`.jks` y `.aab` / `.apk`)
* **Keystore:** Archivo `.jks` incluido en el repositorio.
* **Artefacto Firmado:** `app-release.aab` / `app-release.apk` generado mediante `Build > Generate Signed App Bundle / APK...`.
* *(Agregar aquí la captura de pantalla del archivo `.jks` y del `.aab`/`.apk` generado)*
