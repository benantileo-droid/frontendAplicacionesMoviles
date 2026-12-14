> **Actualización EFT — código pendiente de compilación completa.** Las capturas y referencias de APK de la entrega previa son evidencia histórica, no validación de esta versión. Consultar [ACTUALIZACION_EFT.md](ACTUALIZACION_EFT.md) para probar las funcionalidades nuevas y regenerar el APK.

# ATAPRIAL - Aplicación Móvil

Aplicación Android para la administración de granjas avícolas y el monitoreo de las condiciones ambientales de sus galpones.
## Integrantes

- Benjamín Antileo Pozo
- Matias Caro Bustos

## Asignatura

- Desarrollo de Aplicaciones Móviles (DSY1105)
- Duoc UC
- Evaluación Parcial 4

## Descripción

ATAPRIAL permite consultar y administrar información de granjas, galpones, usuarios y mediciones ambientales mediante una interfaz desarrollada con Jetpack Compose.

La aplicación se comunica con un backend compuesto por cuatro microservicios REST y una API externa de información meteorológica.

## Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material Design 3
- Arquitectura MVVM
- ViewModel
- StateFlow
- Kotlin Coroutines
- Navigation Compose
- Retrofit
- OkHttp
- Gson
- JWT
- Open-Meteo API
- JUnit
- MockWebServer
- Git y GitHub

## Funcionalidades

- Registro de usuarios.
- Inicio y cierre de sesión.
- Autenticación mediante JWT.
- Gestión de usuarios según roles.
- Administración de granjas.
- Administración de galpones.
- Registro de temperatura y humedad.
- Visualización de alertas ambientales.
- Historial individual y general de mediciones.
- Consulta de información meteorológica externa.

## Arquitectura MVVM

El proyecto utiliza el patrón Model-View-ViewModel para separar la interfaz de usuario, la lógica de negocio y el acceso a datos.

```mermaid
flowchart TD
    A[Interfaz Jetpack Compose]
    A --> B[ViewModel]
    B --> C[Repository]
    C --> D[Retrofit y OkHttp]
    D --> E[Microservicios Spring Boot]
    E --> F[(MariaDB)]
    B --> G[Open-Meteo API]
```

## Organización del proyecto

```text
com.example.ataprial
├── data
│   ├── dto
│   ├── model
│   ├── remote
│   ├── repository
│   └── session
├── ui
│   ├── navigation
│   ├── screen
│   ├── theme
│   └── viewmodel
└── MainActivity.kt
```

### Capas principales

- Model: representación de las entidades del sistema.
- DTO: transferencia de información entre la aplicación y el backend.
- Remote: interfaces y clientes HTTP.
- Repository: acceso a los microservicios.
- Session: administración del token JWT.
- ViewModel: gestión del estado, validaciones y lógica de negocio.
- Screen: interfaz de usuario.
- Navigation: navegación entre pantallas.

## Integración con microservicios

| Microservicio | Dirección desde el emulador |
|---|---|
| Usuarios | http://10.0.2.2:8081 |
| Granjas | http://10.0.2.2:8082 |
| Galpones | http://10.0.2.2:8083 |
| Medición | http://10.0.2.2:8084 |

Retrofit y OkHttp permiten consumir los endpoints REST.

AuthInterceptor incorpora el token JWT en las solicitudes protegidas.

La persistencia de usuarios, granjas, galpones y mediciones se realiza mediante los microservicios y MariaDB.

## API externa

La aplicación consume Open-Meteo para consultar información meteorológica de Melipilla.

Sitio oficial:

https://open-meteo.com/

La API externa utiliza un cliente Retrofit independiente y no recibe el token JWT de los microservicios propios.
### Endpoint de Open-Meteo

- Método HTTP: GET
- URL base: https://api.open-meteo.com/
- Endpoint: /v1/forecast

La información obtenida corresponde a las condiciones
meteorológicas de Melipilla y se visualiza en la pantalla
principal de la aplicación.

La conexión se realiza mediante Retrofit y OkHttp,
utilizando un cliente independiente de los microservicios
propios, sin enviar el token JWT a la API externa.

## Seguridad

El sistema utiliza autenticación mediante JWT y tres roles de usuario:

- JEFATURA
- SUPERVISOR
- OPERARIO
- VISOR (consulta de granjas, galpones e historial; sin escritura de datos de monitoreo)

Las funcionalidades disponibles dependen del rol autenticado.

La autorización de las solicitudes también se valida desde el backend.

## Requisitos técnicos

- Android Studio.
- SDK de Android 37 para compilación.
- Android API 24 o superior para instalación.
- Target SDK 36.
- Emulador oficial de Android.
- Backend ATAPRIAL configurado y ejecutándose.
- Conexión a Internet para consultar Open-Meteo.

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/benantileo-droid/frontendAplicacionesMoviles.git
```

### 2. Configurar el backend

Clonar y configurar el siguiente repositorio:

https://github.com/MatiCaroB/BackendAplicacionesMoviles

Seguir las instrucciones de su README.

Iniciar MariaDB y los cuatro microservicios.

### 3. Abrir el proyecto

1. Abrir Android Studio.
2. Seleccionar Open.
3. Seleccionar la carpeta del proyecto.
4. Sincronizar las dependencias de Gradle.
5. Configurar el SDK solicitado si es necesario.

### 4. Ejecutar la aplicación

1. Iniciar el emulador.
2. Seleccionar el módulo app.
3. Presionar Run.
4. Iniciar sesión con un usuario registrado en el backend.

El host 10.0.2.2 permite que el emulador acceda a los servicios ejecutados en el computador anfitrión.

No es necesario modificar las direcciones IP al ejecutar el proyecto en otro computador mediante el emulador oficial, siempre que los microservicios mantengan sus puertos.

## Pruebas unitarias

Se implementaron 123 pruebas automatizadas mediante JUnit, Kotlin Coroutines Test y MockWebServer.

Las pruebas incluyen:

- Validación de formularios.
- Autenticación y gestión de sesión.
- Interceptores HTTP.
- Consumo de microservicios.
- Manejo de errores.
- Gestión de granjas.
- Gestión de galpones.
- Historial de mediciones.
- Consumo de información meteorológica.
- Lógica de ViewModels y Repository.

### Resultados

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 123 |
| Pruebas aprobadas | 123 |
| Pruebas fallidas | 0 |

### Cobertura de código

Resultados obtenidos antes de la limpieza final del código obsoleto de Room:

| Componente | Cobertura de líneas |
|---|---:|
| ViewModels | 88% |
| Repository | 84% |
| Model | 97% |
| DTO | 93% |
| Session | 100% |
| Aplicación completa | 24% |

Los porcentajes de ViewModel y Repository corresponden a las capas principales de lógica evaluadas.

La cobertura global incluye las pantallas y otros componentes que no fueron cubiertos por las pruebas unitarias.

Las 123 pruebas se ejecutaron nuevamente después de la eliminación de Room y KSP, obteniendo resultados satisfactorios.

### Ejecutar las pruebas

Desde Android Studio:

1. Abrir el paquete com.example.ataprial (test).
2. Seleccionar Run Tests.
3. Seleccionar Run with Coverage para consultar la cobertura.

También pueden ejecutarse mediante Gradle en Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

Las pruebas unitarias no necesitan los microservicios activos.

## APK firmado

Se generó una versión release firmada de la aplicación:

- Archivo: app-release.apk
- Versión: 1.0
- Version code: 1
- Application ID: com.example.ataprial
- Alias de firma: ataprial

### Instalación del APK

1. Iniciar el emulador de Android.
2. Desinstalar la versión debug si está instalada.
3. Arrastrar el APK firmado hacia el emulador.
4. Iniciar los cuatro microservicios y MariaDB.
5. Abrir la aplicación.

El APK está configurado para un entorno local mediante el emulador oficial de Android.

Para utilizarlo en un dispositivo físico se requiere configurar una dirección accesible del backend y generar nuevamente el APK.

El archivo JKS y sus contraseñas se mantienen fuera del repositorio por seguridad.

## Consideraciones

El proyecto fue desarrollado para un entorno académico.

Las comunicaciones HTTP locales permiten conectar el emulador con el backend. Para un entorno productivo se recomienda utilizar HTTPS y una configuración segura de infraestructura.

## Evidencias del proyecto

### APK firmado y llave JKS

![APK firmado y JKS](evidencias/apk-firmado.png)

### Pruebas unitarias de Android

![123 pruebas aprobadas](evidencias/pruebas-android.png)

### Cobertura de Android

![Cobertura Android](evidencias/cobertura-android.png)

### Cobertura del microservicio de Usuarios

![Usuarios](evidencias/cobertura-usuarios.png)

### Cobertura del microservicio de Granjas

![Granjas](evidencias/cobertura-granjas.png)

### Cobertura del microservicio de Galpones

![Galpones](evidencias/cobertura-galpones.png)

### Cobertura del microservicio de Medición

![Medicion](evidencias/cobertura-medicion.png)

### Planificación y trabajo colaborativo

![Tablero Trello](evidencias/trello.png)

## Descarga de la aplicación

La aplicación ATAPRIAL dispone de un APK firmado,
listo para instalar y ejecutar en Android.

APK de la versión EFT pendiente de regeneración y validación en Android Studio.

## Proyecto académico

ATAPRIAL - Desarrollo de Aplicaciones Móviles.

Duoc UC.
