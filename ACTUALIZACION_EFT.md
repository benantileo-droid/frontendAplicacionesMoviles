# ATAPRIAL — actualización EFT (Android)

## Cambios
- VISOR en el enum de Kotlin, selector de usuarios y color. Puede ver granjas, galpones e historial; botón Medir deshabilitado. Supervisor puede editar galpones, sin crear/eliminar. Backend aplica permisos.
- Pantalla Usuario: Mi perfil para los cuatro roles. Cambia nombre y correo con contraseña actual, manteniendo rol y clave; cerrar sesión y volver a entrar. Jefatura tiene botón para emitir códigos de recuperación de forma privada.
- Login: botón ¿Olvidaste tu contraseña? El usuario solicita a Jefatura un código después de verificar identidad, lo ingresa junto al correo y nueva contraseña. No se envía correo automáticamente.
- Nota local por usuario: SQLiteOpenHelper (NotaDao + entidad NotaLocal), NotaRepository con Dispatchers.IO y NotaViewModel. Guardar, leer, actualizar y eliminar una nota privada de hasta 500 caracteres. No requiere Room/KSP ni dependencias nuevas; los datos no van al backend. No guardar secretos. La nota se conserva tras cerrar y abrir la app; para acceder hace falta una sesión autenticada. No implica login offline. Base local excluida de las reglas de backup.
- GranjasScreen y GranjasViewModel coherentes con el ZIP original: guardarGranja(id, nombre, ubicacion, callback). Se vuelve a la versión original, sin el atributo direccion de la práctica anterior.

## Ejecutar y probar
1. Abrir proyecto en Android Studio, Sync Gradle y Run. Backend debe estar operativo; mantener 10.0.2.2:8081–8084 en emulador.
2. Probar JEFATURA, SUPERVISOR, OPERARIO y VISOR. Intentar operaciones permitidas y prohibidas en backend y frontend.
3. Crear usuario de prueba, modificar nombre/correo con contraseña actual, iniciar sesión con correo nuevo. Verificar que contraseña incorrecta y correo duplicado se rechazan.
4. Como JEFATURA generar código para usuario de prueba, cerrar sesión, usar recuperación en Login, comprobar que la contraseña anterior deja de funcionar y que el código usado no se acepta de nuevo.
5. En Mi nota local guardar texto, cerrar diálogo, volver a abrirlo; reiniciar la app y volver a iniciar sesión para comprobar persistencia. Actualizar y eliminar. Con sesión abierta, probar la nota sin red. Otro usuario no debe ver la nota del primero.
6. Ejecutar en PowerShell ` .\gradlew.bat :app:testDebugUnitTest ` y con emulador conectado ` .\gradlew.bat :app:connectedDebugAndroidTest `. Las pruebas nuevas son CuentaTest, CuentaViewModelTest y NotaDaoTest. Repetir cobertura en ViewModel/Repository; el porcentaje actualizado no está verificado.

## APK firmado (pendiente)
No se entrega un APK viejo como si contuviera estos cambios. Copiar keystore.properties.example como keystore.properties (ignorado por Git), completar valores reales con el JKS existente. No subir este archivo ni el JKS público. Ejecutar ` .\gradlew.bat :app:assembleRelease ` o usar Android Studio > Build > Generate Signed Bundle / APK. Confirmar firma, instalar y probar. Copiar APK actualizado a entrega/app-release.apk y renovar evidencias/README antes de la entrega. Las imágenes y cobertura previas son históricas.

## Git
Extraer el ZIP y copiar el contenido de su carpeta raíz sobre una copia limpia del repositorio existente, preservando .git, local.properties y configuración privada. Verificar cambios con git status y git diff. No copiar un .git ajeno. Solo hacer commit/push antes del plazo autorizado por el docente y tras probar. Si hay cambios locales no presentes en el ZIP original, conservar un respaldo para revisar antes de sustituirlos.
