# Gestión Móvil de Oportunidades y Activaciones Corporativas

**Nombre de la app:** GestionEventos
**Asignatura:** DSY1105 - Desarrollo de Aplicaciones Móviles
**Evaluación:** Parcial 4 (Encargo del estudiante)

## Integrantes

- Joaquín Sepúlveda
- Marcelo Moyano

## Descripción del proyecto

Aplicación móvil nativa para Android (Kotlin + Jetpack Compose) que resuelve la problemática de una agencia de marketing directo: centralizar, priorizar y dar seguimiento a las oportunidades de activación en eventos corporativos, municipales y ferias.

La app se conecta a un **microservicio propio en Spring Boot con base de datos MySQL** para el CRUD de oportunidades, y consume además una **API externa** mediante Retrofit.

## Funcionalidades

- **Login y roles:** Ejecutivo, Supervisor, Marketing y Directivo, cada uno con su propio panel y permisos.
- **CRUD de oportunidades** (crear, listar, editar y eliminar) contra el microservicio. Room se usa como caché local y la lista se sincroniza con el servidor al abrir la app.
- **Búsqueda y filtros** por texto y por estado.
- **Formularios con validaciones** en el ViewModel, con mensajes de error y estado de carga.
- **Historial de cambios** por oportunidad, con responsable, estado y prioridad.
- **Recursos nativos:** cámara (foto de la oportunidad) y ubicación del evento.
- **Catálogo de eventos externos** consumido desde una API pública vía Retrofit.
- **Pruebas unitarias** con MockK sobre los ViewModels y el repositorio de la API externa.

## Arquitectura y tecnologías

- **App:** Kotlin, Jetpack Compose, Material Design 3, MVVM, StateFlow, Navigation Compose, Room, Retrofit + Gson.
- **Backend:** Spring Boot (Java 17), Spring Web, Spring Data JPA, Validation, MySQL.
- **Pruebas:** JUnit, MockK, kotlinx-coroutines-test.

## Código fuente

```
moviles_Proyect/
├── app/                           App móvil (Kotlin / Compose)
├── backend/oportunidades-service/ Microservicio Spring Boot
├── keystore/gestion_eventos.jks   Llave de firma del APK
└── release/gestion_eventos.apk    APK firmado
```

## Endpoints

### Propios (microservicio `oportunidades-service`, puerto 8080)

| Método | Endpoint                  | Descripción                   | Respuesta       |
| ------ | ------------------------- | ----------------------------- | --------------- |
| GET    | `/api/oportunidades`      | Lista todas las oportunidades | 200             |
| GET    | `/api/oportunidades/{id}` | Obtiene una oportunidad       | 200 / 404       |
| POST   | `/api/oportunidades`      | Crea una oportunidad          | 201 / 400       |
| PUT    | `/api/oportunidades/{id}` | Actualiza una oportunidad     | 200 / 404 / 400 |
| DELETE | `/api/oportunidades/{id}` | Elimina una oportunidad       | 204 / 404       |

Los campos `nombre`, `tipo`, `prioridad` y `estado` son obligatorios (si faltan, responde 400).

### Externos

| Método | Endpoint                                     | Uso                                        |
| ------ | -------------------------------------------- | ------------------------------------------ |
| GET    | `https://jsonplaceholder.typicode.com/posts` | Alimenta el "Catálogo de Eventos Externos" |

## Instrucciones para ejecutar el proyecto

### 1. Base de datos y microservicio

1. Enciende **MySQL** (por ejemplo con XAMPP) en el puerto 3306.
2. Abre `backend/oportunidades-service/src/main/resources/application.properties` y ajusta `spring.datasource.username` y `spring.datasource.password` según tu MySQL. La base `oportunidades_db` y la tabla se crean solas.
3. Ejecuta el microservicio, desde IntelliJ (clase `OportunidadesServiceApplication`) o con:
   ```
   cd backend/oportunidades-service
   ./mvnw spring-boot:run
   ```
4. Comprueba que `http://localhost:8080/api/oportunidades` responde `[]` o la lista de oportunidades.

### 2. App móvil

1. Abre la carpeta raíz del proyecto en Android Studio y espera a que Gradle sincronice.
2. Inicia un emulador (Android 7.0 / API 24 o superior).
3. Conecta el emulador con el backend antes de abrir la app:
   ```
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
   ```
   La URL base está en `data/remote/RetrofitCliente.kt` (`http://localhost:8080/`). Con otro emulador sin ese comando se puede usar `http://10.0.2.2:8080/`, y en un celular físico la IP de la PC en la misma red.
4. Ejecuta la app con ▶ y entra con las credenciales de abajo.

### 3. Pruebas unitarias

```
./gradlew test
```

Clases de prueba: `LoginViewModelTest`, `OportunidadViewModelTest` y `EventosExternosRepositoryTest`.

### Credenciales de prueba

| Rol        | Usuario               | Contraseña |
| ---------- | --------------------- | ---------- |
| Ejecutivo  | ejecutivo@agencia.cl  | 1234       |
| Supervisor | supervisor@agencia.cl | 1234       |
| Marketing  | marketing@agencia.cl  | 1234       |
| Directivo  | admin                 | 123        |

## APK firmado y llave de firma

- **APK firmado:** `release/gestion_eventos.apk`
- **Archivo .jks:** `keystore/gestion_eventos.jks`
- **Alias:** `gestioneventos_key`
- **Contraseña del almacén y de la clave:** `Gestion2026!`

La configuración de firma está en `app/build.gradle.kts` (bloque `signingConfigs`). Para regenerar el APK:

```
./gradlew assembleRelease
```

El resultado queda en `app/build/outputs/apk/release/app-release.apk`.

Verificación de la firma (`apksigner verify --verbose --print-certs`):

- Resultado: `Verifies`, firmado con el esquema v2.
- Certificado: `CN=Joaquin Sepulveda, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL`.

![Verificación de la firma del APK](docs/firma-apk.png)

> Nota: las contraseñas se dejan visibles solo por requisito académico de la evaluación.

## Evidencia de trabajo colaborativo

- **Repositorio:** https://github.com/Marquelo/moviles_Proyect
- **Commits por persona:** https://github.com/Marquelo/moviles_Proyect/commits/main (también con `git shortlog -sn`)
- **Tablero Trello:** https://trello.com/b/uxQq7UMk/manejooportunidades

Reparto del trabajo: diseño de UI, ViewModels y validaciones, navegación y roles, microservicio Spring Boot, integración con Retrofit, pruebas unitarias y firma del APK.

## Evidencia del funcionamiento

![CRUD en MySQL](docs/crud-mysql.png)
