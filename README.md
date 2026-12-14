> **ActualizaciÃ³n EFT â€” cÃ³digo pendiente de compilaciÃ³n completa.** Las capturas y referencias de APK de la entrega previa son evidencia histÃ³rica, no validaciÃ³n de esta versiÃ³n. Consultar [ACTUALIZACION_EFT.md](ACTUALIZACION_EFT.md) para consultar las funcionalidades nuevas y las instrucciones de ejecución.

# ATAPRIAL - AplicaciÃ³n MÃ³vil

AplicaciÃ³n Android para la administraciÃ³n de granjas avÃ­colas y el monitoreo de las condiciones ambientales de sus galpones.
## Integrantes

- BenjamÃ­n Antileo Pozo
- Matias Caro Bustos

## Asignatura

- Desarrollo de Aplicaciones MÃ³viles (DSY1105)
- Duoc UC
- EvaluaciÃ³n Parcial 4

## DescripciÃ³n

ATAPRIAL permite consultar y administrar informaciÃ³n de granjas, galpones, usuarios y mediciones ambientales mediante una interfaz desarrollada con Jetpack Compose.

La aplicaciÃ³n se comunica con un backend compuesto por cuatro microservicios REST y una API externa de informaciÃ³n meteorolÃ³gica.

## TecnologÃ­as utilizadas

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
- Inicio y cierre de sesiÃ³n.
- AutenticaciÃ³n mediante JWT.
- GestiÃ³n de usuarios segÃºn roles.
- AdministraciÃ³n de granjas.
- AdministraciÃ³n de galpones.
- Registro de temperatura y humedad.
- VisualizaciÃ³n de alertas ambientales.
- Historial individual y general de mediciones.
- Consulta de informaciÃ³n meteorolÃ³gica externa.

## Arquitectura MVVM

El proyecto utiliza el patrÃ³n Model-View-ViewModel para separar la interfaz de usuario, la lÃ³gica de negocio y el acceso a datos.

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

## OrganizaciÃ³n del proyecto

```text
com.example.ataprial
â”œâ”€â”€ data
â”‚   â”œâ”€â”€ dto
â”‚   â”œâ”€â”€ model
â”‚   â”œâ”€â”€ remote
â”‚   â”œâ”€â”€ repository
â”‚   â””â”€â”€ session
â”œâ”€â”€ ui
â”‚   â”œâ”€â”€ navigation
â”‚   â”œâ”€â”€ screen
â”‚   â”œâ”€â”€ theme
â”‚   â””â”€â”€ viewmodel
â””â”€â”€ MainActivity.kt
```

### Capas principales

- Model: representaciÃ³n de las entidades del sistema.
- DTO: transferencia de informaciÃ³n entre la aplicaciÃ³n y el backend.
- Remote: interfaces y clientes HTTP.
- Repository: acceso a los microservicios.
- Session: administraciÃ³n del token JWT.
- ViewModel: gestiÃ³n del estado, validaciones y lÃ³gica de negocio.
- Screen: interfaz de usuario.
- Navigation: navegaciÃ³n entre pantallas.

## IntegraciÃ³n con microservicios

| Microservicio | DirecciÃ³n desde el emulador |
|---|---|
| Usuarios | http://10.0.2.2:8081 |
| Granjas | http://10.0.2.2:8082 |
| Galpones | http://10.0.2.2:8083 |
| MediciÃ³n | http://10.0.2.2:8084 |

Retrofit y OkHttp permiten consumir los endpoints REST.

AuthInterceptor incorpora el token JWT en las solicitudes protegidas.

La persistencia de usuarios, granjas, galpones y mediciones se realiza mediante los microservicios y MariaDB.

## API externa

La aplicaciÃ³n consume Open-Meteo para consultar informaciÃ³n meteorolÃ³gica de Melipilla.

Sitio oficial:

https://open-meteo.com/

La API externa utiliza un cliente Retrofit independiente y no recibe el token JWT de los microservicios propios.
### Endpoint de Open-Meteo

- MÃ©todo HTTP: GET
- URL base: https://api.open-meteo.com/
- Endpoint: /v1/forecast

La informaciÃ³n obtenida corresponde a las condiciones
meteorolÃ³gicas de Melipilla y se visualiza en la pantalla
principal de la aplicaciÃ³n.

La conexiÃ³n se realiza mediante Retrofit y OkHttp,
utilizando un cliente independiente de los microservicios
propios, sin enviar el token JWT a la API externa.

## Seguridad

El sistema utiliza autenticaciÃ³n mediante JWT y cuatro roles de usuario:

- JEFATURA
- SUPERVISOR
- OPERARIO
- VISOR (consulta de granjas, galpones e historial; sin escritura de datos de monitoreo)

Las funcionalidades disponibles dependen del rol autenticado.

La autorizaciÃ³n de las solicitudes tambiÃ©n se valida desde el backend.

## Requisitos tÃ©cnicos

- Android Studio.
- SDK de Android 37 para compilaciÃ³n.
- Android API 24 o superior para instalaciÃ³n.
- Target SDK 36.
- Emulador oficial de Android.
- Backend ATAPRIAL configurado y ejecutÃ¡ndose.
- ConexiÃ³n a Internet para consultar Open-Meteo.

## InstalaciÃ³n y ejecuciÃ³n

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

### 4. Ejecutar la aplicaciÃ³n

1. Iniciar el emulador.
2. Seleccionar el mÃ³dulo app.
3. Presionar Run.
4. Iniciar sesiÃ³n con un usuario registrado en el backend.

El host 10.0.2.2 permite que el emulador acceda a los servicios ejecutados en el computador anfitriÃ³n.

No es necesario modificar las direcciones IP al ejecutar el proyecto en otro computador mediante el emulador oficial, siempre que los microservicios mantengan sus puertos.

## Pruebas unitarias

Se implementaron 123 pruebas automatizadas mediante JUnit, Kotlin Coroutines Test y MockWebServer.

Las pruebas incluyen:

- ValidaciÃ³n de formularios.
- AutenticaciÃ³n y gestiÃ³n de sesiÃ³n.
- Interceptores HTTP.
- Consumo de microservicios.
- Manejo de errores.
- GestiÃ³n de granjas.
- GestiÃ³n de galpones.
- Historial de mediciones.
- Consumo de informaciÃ³n meteorolÃ³gica.
- LÃ³gica de ViewModels y Repository.

### Resultados

| Indicador | Resultado |
|---|---:|
| Pruebas ejecutadas | 123 |
| Pruebas aprobadas | 123 |
| Pruebas fallidas | 0 |

### Cobertura de cÃ³digo

Resultados obtenidos antes de la limpieza final del cÃ³digo obsoleto de Room:

| Componente | Cobertura de lÃ­neas |
|---|---:|
| ViewModels | 88% |
| Repository | 84% |
| Model | 97% |
| DTO | 93% |
| Session | 100% |
| AplicaciÃ³n completa | 24% |

Los porcentajes de ViewModel y Repository corresponden a las capas principales de lÃ³gica evaluadas.

La cobertura global incluye las pantallas y otros componentes que no fueron cubiertos por las pruebas unitarias.

Las 123 pruebas se ejecutaron nuevamente despuÃ©s de la eliminaciÃ³n de Room y KSP, obteniendo resultados satisfactorios.

### Ejecutar las pruebas

Desde Android Studio:

1. Abrir el paquete com.example.ataprial (test).
2. Seleccionar Run Tests.
3. Seleccionar Run with Coverage para consultar la cobertura.

TambiÃ©n pueden ejecutarse mediante Gradle en Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

Las pruebas unitarias no necesitan los microservicios activos.

## APK firmado

Se generÃ³ una versiÃ³n release firmada de la aplicaciÃ³n:

- Archivo: app-release.apk
- VersiÃ³n: 1.0
- Version code: 1
- Application ID: com.example.ataprial
- Alias de firma: ataprial

### InstalaciÃ³n del APK

1. Iniciar el emulador de Android.
2. Desinstalar la versiÃ³n debug si estÃ¡ instalada.
3. Arrastrar el APK firmado hacia el emulador.
4. Iniciar los cuatro microservicios y MariaDB.
5. Abrir la aplicaciÃ³n.

El APK estÃ¡ configurado para un entorno local mediante el emulador oficial de Android.

Para utilizarlo en un dispositivo fÃ­sico se requiere configurar una direcciÃ³n accesible del backend y generar nuevamente el APK.

El archivo JKS y sus contraseÃ±as se mantienen fuera del repositorio por seguridad.

## Consideraciones

El proyecto fue desarrollado para un entorno acadÃ©mico.

Las comunicaciones HTTP locales permiten conectar el emulador con el backend. Para un entorno productivo se recomienda utilizar HTTPS y una configuraciÃ³n segura de infraestructura.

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

### Cobertura del microservicio de MediciÃ³n

![Medicion](evidencias/cobertura-medicion.png)

### PlanificaciÃ³n y trabajo colaborativo

![Tablero Trello](evidencias/trello.png)

## Descarga de la aplicaciÃ³n

La aplicaciÃ³n ATAPRIAL dispone de un APK firmado,
listo para instalar y ejecutar en Android.

APK de la versiÃ³n EFT pendiente de regeneraciÃ³n y validaciÃ³n en Android Studio.

## Proyecto acadÃ©mico

ATAPRIAL - Desarrollo de Aplicaciones MÃ³viles.

Duoc UC.

