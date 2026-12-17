# SuperPollo – Monitoreo de galpones avícolas

App Android (Kotlin + Jetpack Compose) para monitorear temperatura y humedad de galpones de pollos,
con inicio de sesión y cuatro roles: **Operario**, **Supervisor**, **Jefatura** y **Administrador**.

**Autor:** Jorge Garcia ([SrJorg](https://github.com/SrJorg))
**Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles — Evaluación Final Transversal

## Funcionalidades
- **Login, registro y recuperación de contraseña** contra usuarios-service. La sesión (id y rol) queda en DataStore;
  cada rol ve su propia barra de navegación e inicio. Las cuentas nuevas parten como Operario.
- **Administrador:** CRUD de galpones (crear, editar, eliminar) y gestión de usuarios (cambiar rol, eliminar).
- **Mi perfil** se guarda en el servidor. En el historial cada usuario puede **editar o eliminar sus propias acciones**.
- Estado de cada galpón calculado por reglas de negocio (temperatura según edad de las aves + humedad).
- Alertas derivadas de las mediciones, tareas del operario y atención de alertas.
- **Formularios validados** en la app (ícono, mensaje y color por campo) y también en el servidor:
  si el servidor rechaza un dato, su mensaje aparece bajo el campo correspondiente.
- Historial de eventos/acciones con filtros, indicadores, tendencias y reportes (gráficos dibujados con Canvas).
- **Animaciones:** entrada escalonada, gráficos animados, contadores, pulso en estado crítico, sacudida en error de formulario, check de confirmación, transiciones de navegación.
- **Persistencia local** con Room (galpones, mediciones, acciones, alertas atendidas, fotos) y DataStore (sesión, perfil y preferencias).
- **Microservicios** vía Retrofit: usuarios (8081), galpones (8082) y alertas/acciones (8083), con MySQL.
- **Recursos nativos:** cámara (foto del galpón), notificaciones (permiso POST_NOTIFICATIONS) y vibración.
- **API externa (Open-Meteo):** el inicio muestra el clima actual de la granja (temperatura, humedad, viento)
  y un consejo para el galpón (calor, frío o humedad alta). No necesita clave. Requiere internet en el celular.
- **Errores de red visibles:** si un servicio no responde, la app lo avisa con un mensaje (snackbar o tarjeta con
  "Reintentar") en vez de fallar en silencio; también avisa cuando se pierde y se recupera la conexión.
- **Ícono y logo propios:** galpón con pollito (ícono adaptativo `ic_launcher_*` y `LogoSuperPollo` en el login).

## Usuarios de prueba
Contraseña de todos: `Pollo1234`

| Rol | Correo |
|---|---|
| Administrador | admin@agropollo.cl |
| Operario | carlos.munoz@agropollo.cl |
| Supervisor | andres.contreras@agropollo.cl |
| Jefatura | rodrigo.morales@agropollo.cl |

Recuperar contraseña: el código de 6 dígitos se "envía" por correo simulado; aparece en la consola de usuarios-service
como `[CORREO SIMULADO] Código de recuperación para ...`.

## Arquitectura (MVVM)
```
data/        modelos, Room (DAOs + migraciones), LocalStore (DataStore: sesión y perfil),
             remote/ (Retrofit + ResultadoApi) y repositorios (Auth, Galpones, Usuarios, Alertas, SuperPollo)
domain/      Validadores, Reglas (estados, indicadores), PerfilRol, ClimaReglas y alertas/ReglaAlerta
nativo/      Cámara, Notificador, Vibración
ui/viewmodel MainViewModel, ViewModels de login/registro/recuperar, Administrador y formularios
ui/screen    pantallas (solo dibujan estado y emiten eventos)
ui/components, ui/theme, ui/navigation
```
### Programación orientada a objetos
| Clase | Concepto | Uso |
|---|---|---|
| `PerfilRol` (sealed class) → `Operario`, `Supervisor`, `Jefatura`, `Administrador` | Herencia + polimorfismo | Cada rol sobrescribe sus permisos (`puedeRegistrar`, `recibeAvisos`, `administra`, título de alertas). La navegación pregunta al perfil en vez de usar `if (rol == ...)`. |
| `ReglaAlerta` (abstract class) → `ReglaTemperatura`, `ReglaHumedad` | Clase abstracta + método plantilla | `evaluar()` es común; cada subclase define cuándo hay alerta y su texto. `generarAlertas` recorre la lista de reglas sin saber cuál es cuál. |
| `ResultadoApi` (sealed class) → `Exito`, `ErrorServidor`, `SinConexion` | Polimorfismo con `when` | Cada pantalla reacciona según el tipo de resultado. |
| `EjecutorTransaccion` (interface) → `TransaccionRoom` | Interfaz / inyección | Permite probar el repositorio sin base de datos. |

## API externa: Open-Meteo
`GET https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&timezone=auto`
(`ClimaApi` → `ClimaRepository` → `ClimaViewModel` → `TarjetaClima`). Gratis y sin clave.

## Endpoints que usa la app
| Servicio | Método y ruta | Uso |
|---|---|---|
| usuarios 8081 | POST /auth/login · /auth/registro · /auth/recuperar · /auth/restablecer | Sesión y contraseña |
| usuarios 8081 | GET /usuarios · GET /usuarios/rol/{rol} · PUT /usuarios/{id} · PUT /usuarios/{id}/rol · DELETE /usuarios/{id} | Perfil, contactos y gestión |
| galpones 8082 | GET /galpones · POST /galpones · PUT /galpones/{id} · DELETE /galpones/{id} | Lista y CRUD |
| alertas 8083 | GET/POST /alertas · PUT /alertas/{clave}/atendida | Alertas |
| alertas 8083 | POST /acciones · PUT /acciones/{id} · DELETE /acciones/{id} | Acciones del historial |

La documentación completa está en el README de la carpeta MICROSERVICIOS.

## Cómo ejecutar
1. Levantar MySQL (XAMPP) y los tres microservicios (ver README de MICROSERVICIOS).
2. Abrir esta carpeta en Android Studio (compatible con AGP 9.2) y sincronizar Gradle.
3. Configurar la IP del PC que corre los servicios: en `gradle.properties` agregar `superpollo.apiHost=192.168.x.x`
   y volver a sincronizar (por defecto `192.168.1.2`). Celular y PC deben estar en la misma red.
4. Ejecutar en el celular o emulador (minSdk 24) e iniciar sesión con un usuario de prueba.
5. Pruebas unitarias: `./gradlew test`.

## Pruebas y cobertura
- 113 pruebas unitarias en `app/src/test` (JUnit 4 + **MockK** + kotlinx-coroutines-test): repositorios
  (Auth, Galpones, Usuarios, Alertas, Clima, SuperPollo, `llamarApi`) y ViewModels (login, registro, recuperar,
  Administrador, formularios, consultas, MainViewModel, clima), más Validadores y Reglas.
- Cobertura de líneas medida con JaCoCo: **ViewModels 98 %, repositorios 97 %**.
- Reporte: `./gradlew createDebugUnitTestCoverageReport` → `app/build/reports/coverage/test/debug/index.html`.

- En builds **debug** se permite HTTP (red local). En **release** se exige HTTPS, salvo hacia `superpollo.apiHost`
  (el PC de los microservicios): Gradle genera `network_security_config.xml` con esa IP.

## APK firmado
- APK: [`app/release/app-release.apk`](app/release/app-release.apk), variante release firmada.
- Llave: `superpollo.jks`. Se guarda fuera del repositorio, en la carpeta que contiene el proyecto, para no publicar las contraseñas. Se entrega al profesor si la solicita.
- Cómo se generó: Android Studio → *Build → Generate Signed App Bundle or APK → APK* → se elige `superpollo.jks`, su alias y contraseñas → variante `release`.
- Antes de generarlo, configurar la IP del PC en `gradle.properties` (`superpollo.apiHost`). La versión release solo permite HTTP hacia esa IP.

## Repositorios y planificación
- App: https://github.com/SrJorg/SuperPollo-App
- Microservicios: https://github.com/SrJorg/SuperPollo-Microservicios
- Tablero Trello: https://trello.com/b/yuysfs6f/superpollo-eft
