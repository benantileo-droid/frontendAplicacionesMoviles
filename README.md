# ATAPRIAL - Aplicación Móvil

Aplicación Android para la administración de granjas avícolas y el monitoreo de las condiciones ambientales de sus galpones.

**Versión EFT:** aplicación compilada, probada y validada mediante pruebas unitarias, pruebas instrumentadas y ejecución del APK firmado.

## Integrantes

- Benjamín Antileo Pozo
- Matias Caro Bustos

## Asignatura

- Desarrollo de Aplicaciones Móviles (DSY1105).
- Duoc UC.
- Evaluación Final Transversal (EFT).

## Descripción

ATAPRIAL permite consultar y administrar información de granjas, galpones, usuarios y mediciones ambientales mediante una interfaz desarrollada con Jetpack Compose.

La aplicación se comunica con cuatro microservicios REST y una API externa de información meteorológica. También incorpora almacenamiento local mediante SQLite.

## Tecnologías utilizadas

- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material Design 3.
- Arquitectura MVVM.
- ViewModel.
- StateFlow.
- Kotlin Coroutines.
- Navigation Compose.
- Retrofit.
- OkHttp.
- Gson.
- SQLite.
- JWT.
- Open-Meteo API.
- JUnit.
- MockWebServer.
- Git y GitHub.

## Funcionalidades

- Registro de usuarios.
- Inicio y cierre de sesión.
- Autenticación mediante JWT.
- Gestión de usuarios con cuatro roles diferenciados.
- Modificación del perfil personal.
- Recuperación de contraseña mediante código temporal.
- Creación, consulta, modificación y eliminación de notas personales mediante almacenamiento local.
- Administración de granjas.
- Administración de galpones.
- Registro de temperatura y humedad.
- Visualización de alertas ambientales.
- Notificaciones y vibración.
- Historial individual y general de mediciones.
- Consulta de información meteorológica externa.

## Arquitectura MVVM

El proyecto utiliza el patrón Model-View-ViewModel para separar la interfaz de usuario, la lógica de negocio y el acceso a datos.

```mermaid
flowchart TD
    A[Interfaz Jetpack Compose] --> B[ViewModel]
    B --> C[Repository]
    C --> D[Retrofit y OkHttp]
    D --> E[Microservicios Spring Boot]
    E --> F[(MariaDB)]
    C --> G[Open-Meteo API]
    C --> H[NotaDao]
    H --> I[(SQLite)]
```

## Organización del proyecto

```text
com.example.ataprial
├── data
│   ├── local
│   ├── model
│   ├── remote
│   │   └── dto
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
- Repository: acceso a microservicios y almacenamiento local.
- Local: persistencia de notas mediante SQLite y DAO.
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

### Rutas principales

| Microservicio | Ruta base |
|---|---|
| Usuarios | /api/usuarios |
| Granjas | /api/granjas |
| Galpones | /api/v1/galpon |
| Medición | /api/v1/medicion |

Retrofit y OkHttp permiten consumir los endpoints REST.

AuthInterceptor incorpora el token JWT en las solicitudes protegidas.

La persistencia de usuarios, granjas, galpones y mediciones se realiza mediante los microservicios y MariaDB.

La documentación completa de endpoints se encuentra disponible mediante Swagger en cada microservicio.

## Almacenamiento local

La aplicación utiliza SQLite para almacenar notas personales de los usuarios.

La implementación separa el acceso a datos mediante NotaDao, NotaRepository y NotaViewModel.

Las notas permanecen almacenadas después de cerrar y volver a abrir la aplicación.

Esta funcionalidad fue validada mediante ejecución manual y pruebas instrumentadas en el emulador.

## Recursos nativos

La aplicación utiliza notificaciones y vibración para informar sobre condiciones ambientales que requieren atención.

Las funcionalidades nativas permiten complementar la visualización de alertas ambientales.

## API externa

La aplicación consume Open-Meteo para consultar información meteorológica de Melipilla.

- Sitio oficial: https://open-meteo.com/
- Método HTTP: GET.
- URL base: https://api.open-meteo.com/
- Endpoint: /v1/forecast.

La información meteorológica se visualiza en la pantalla principal de la aplicación.

La API externa utiliza un cliente Retrofit independiente y no recibe el token JWT de los microservicios propios.

## Seguridad y roles

El sistema utiliza autenticación mediante JWT y cuatro roles diferenciados.

| Rol | Responsabilidades principales |
|---|---|
| JEFATURA | Administración general del sistema y gestión de usuarios. |
| SUPERVISOR | Supervisión y modificación de galpones existentes. |
| OPERARIO | Registro de mediciones y consulta de información autorizada. |
| VISOR | Consulta de granjas, galpones e historial, sin modificación de datos de monitoreo. |

Las funcionalidades disponibles dependen del rol autenticado.

La autorización de las solicitudes también se valida desde el backend.

Se incorpora modificación del perfil personal y recuperación de contraseña mediante códigos temporales.

Las claves privadas, contraseñas y archivos de firma no deben publicarse en el repositorio.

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

Clonar el repositorio:

https://github.com/MatiCaroB/BackendAplicacionesMoviles

Seguir las instrucciones de configuración de su README.

Iniciar MariaDB y los cuatro microservicios, utilizando los archivos de configuración privada correspondientes.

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

## Pruebas automatizadas

Se implementaron pruebas mediante JUnit, Kotlin Coroutines Test, MockWebServer y pruebas instrumentadas de Android.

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
- Lógica de ViewModels y repositorios.
- Modificación de perfil.
- Recuperación de contraseña.
- Persistencia local mediante SQLite.

### Resultados EFT

Resultados obtenidos el 14 de diciembre de 2026.

| Tipo de prueba | Ejecutadas | Aprobadas | Fallidas |
|---|---:|---:|---:|
| Unitarias | 141 | 141 | 0 |
| Instrumentadas | 2 | 2 | 0 |
| Total | 143 | 143 | 0 |

### Cobertura de código Android

| Componente | Líneas cubiertas | Cobertura |
|---|---:|---:|
| ViewModels | 428/491 | 87,2 % |
| Repositorios | 46/61 | 75,4 % |
| Modelos | 42/46 | 91,3 % |
| DTO | 46/49 | 93,9 % |
| Sesión | 4/4 | 100 % |
| Remote | 31/47 | 66 % |
| ViewModels y repositorios combinados | 474/552 | 85,87 % |
| Aplicación completa | 597/1862 | 32,1 % |

La cobertura combinada de ViewModels y repositorios representa las dos capas principales de lógica evaluadas y supera el objetivo del 80 %.

La cobertura global incluye pantallas, navegación, temas y otros componentes no cubiertos por estas pruebas unitarias.

Los resultados de las pruebas instrumentadas de SQLite se registran por separado y no están incorporados en este informe de cobertura.

### Cobertura de los microservicios

| Microservicio | Capa Service | Cobertura global |
|---|---:|---:|
| Usuarios | 98,2 % | 85,9 % |
| Granjas | 100 % | 89 % |
| Galpones | 80 % | 71,8 % |
| Medición | 100 % | 95,1 % |

La cobertura combinada de líneas de las capas Service es de 95,22 % (199 de 209 líneas).

### Ejecutar las pruebas unitarias

Desde Android Studio:

1. Abrir el paquete com.example.ataprial de pruebas.
2. Seleccionar Run Tests.
3. Seleccionar Run with Coverage para consultar la cobertura.

También pueden ejecutarse mediante Gradle en Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

Las pruebas unitarias no necesitan los microservicios activos.

### Ejecutar las pruebas instrumentadas

Con el emulador de Android encendido:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

## APK firmado

Se generó y validó una versión release firmada de la aplicación.

- Archivo: app-release.apk.
- Versión: 1.0.
- Version code: 1.
- Application ID: com.example.ataprial.
- Alias de firma: ataprial.

### Configuración de firma

El proyecto incorpora una configuración de firma mediante Gradle y un archivo keystore.properties.example como referencia.

El archivo JKS y sus contraseñas se mantienen fuera del repositorio por seguridad.

### Instalación del APK

1. Iniciar el emulador de Android.
2. Desinstalar la versión debug si está instalada con una firma diferente. Esto eliminará los datos locales de esa instalación.
3. Arrastrar el APK firmado hacia el emulador.
4. Iniciar los cuatro microservicios y MariaDB.
5. Abrir la aplicación e iniciar sesión.

El APK está configurado para un entorno local mediante el emulador oficial de Android.

Para utilizarlo en un dispositivo físico se requiere configurar una dirección accesible del backend y generar nuevamente el APK.

## Consideraciones

El proyecto fue desarrollado para un entorno académico.

Las comunicaciones HTTP locales permiten conectar el emulador con el backend. Para un entorno productivo se recomienda utilizar HTTPS y una configuración segura de infraestructura.

## Evidencias del proyecto

### APK firmado

![APK firmado](evidencias/apk-firmado.png)

### Pruebas unitarias de Android

![Pruebas unitarias Android](evidencias/pruebas-android.png)

### Cobertura de Android

![Cobertura Android](evidencias/cobertura-android.png)

### Cobertura del microservicio de Usuarios

![Usuarios](evidencias/cobertura-usuarios.png)

### Cobertura del microservicio de Granjas

![Granjas](evidencias/cobertura-granjas.png)

### Cobertura del microservicio de Galpones

![Galpones](evidencias/cobertura-galpones.png)

### Cobertura del microservicio de Medición

![Medición](evidencias/cobertura-medicion.png)

### Planificación y trabajo colaborativo

![Tablero Trello](evidencias/trello.png)

## Descarga de la aplicación

[Descargar APK firmado de ATAPRIAL](entrega/app-release.apk)

## Documentación adicional

[Actualización de funcionalidades EFT](ACTUALIZACION_EFT.md)

## Proyecto académico

ATAPRIAL - Desarrollo de Aplicaciones Móviles.

Duoc UC.
