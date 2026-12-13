# Gestión de eventos

API REST de eventos protegida con Spring Security y JWT. Requiere JDK 25; se
ejecutan las tareas Gradle desde esta carpeta, que contiene `build.gradle`.

## Ejecutar y probar en Windows

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.5.1'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat clean test
$secret = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($secret)
$env:JWT_SECRET = [Convert]::ToBase64String($secret)
$env:DEV_ORGANIZER_USERNAME = 'organizadorDemo'
$env:DEV_ORGANIZER_EMAIL = 'organizador-demo@example.test'
$env:DEV_ORGANIZER_PASSWORD = 'Define-una-clave-local-larga'
.\gradlew.bat bootRun
```

El perfil `dev` se activa por defecto y utiliza H2 en memoria con datos de
demostración. El secreto JWT se lee desde `JWT_SECRET` y debe ser una clave
Base64 que represente al menos 32 bytes. `JWT_TTL_SECONDS` controla su duración
(900 segundos por defecto). No guardes el secreto en el repositorio. Para
permitir otro origen Angular, configura `CORS_ALLOWED_ORIGINS` con una lista
separada por comas; por defecto se permite `http://localhost:4200`. Se permiten
los métodos GET, POST, PUT, PATCH, DELETE y OPTIONS, y las cabeceras
Authorization, Content-Type y Accept.

Para probar los permisos de `ORGANIZADOR` en el perfil `dev`, configura también
las tres variables `DEV_ORGANIZER_*` del ejemplo antes de arrancar. Se crea una
cuenta de desarrollo con contraseña BCrypt; no hay una cuenta ni contraseña
predeterminada. Usa valores solo locales, no los guardes en el repositorio y no
configures estas variables en producción. Si no las defines, no se crea esa
cuenta. El registro público siempre asigna `PARTICIPANTE`.

## Autenticación

`POST /auth/register` crea siempre un usuario `PARTICIPANTE`; el DTO no acepta
el rol. `POST /auth/login` recibe `username` y `password` y devuelve
`tokenType`, `accessToken` y `expiresInSeconds`.

```json
{
  "username": "ana123",
  "email": "ana@example.test",
  "password": "una-clave-de-ejemplo"
}
```

Respuesta de registro (`201 Created`):

```json
{
  "id": 12,
  "username": "ana123",
  "email": "ana@example.test",
  "rol": "PARTICIPANTE"
}
```

Respuesta de login (`200 OK`; usa el token devuelto, no este texto de ejemplo):

```json
{
  "tokenType": "Bearer",
  "accessToken": "<JWT>",
  "expiresInSeconds": 900
}
```

Utiliza el token devuelto como `Authorization: Bearer <accessToken>`.
`GET /auth/me` devuelve `200 OK` con el usuario autenticado, sin su hash:

```json
{
  "id": 12,
  "username": "ana123",
  "email": "ana@example.test",
  "rol": "PARTICIPANTE"
}
```

`POST /auth/logout` devuelve `204 No Content` y revoca el token actual hasta
que expire. La lista de revocación es en memoria y se pierde al reiniciar la
aplicación. Las credenciales de los ejemplos son ficticias; no reutilices una
contraseña real en documentación ni capturas.

Las respuestas de seguridad usan el mismo formato JSON. Sin autenticación se
devuelve `401`; con rol insuficiente se devuelve `403`:

```json
{
  "timestamp": "2026-12-13T20:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "No tienes permisos para esta operación",
  "path": "/api/v1/eventos"
}
```

## Roles y rutas

- Públicas: `POST /auth/register` y `POST /auth/login`.
- Requieren autenticación: consultas de eventos, organizadores y participantes;
  `GET /auth/me`; `POST /auth/logout`; y creación de participantes.
- La contraseña del registro de participante legado también se almacena con
  BCrypt y nunca se devuelve en las respuestas.
- Requieren `ORGANIZADOR`: crear, editar y borrar eventos, y crear organizadores.
- El resto de rutas requiere un JWT válido. Un usuario autenticado sin rol
  suficiente recibe HTTP 403; sin token válido recibe HTTP 401.

Los eventos se crean con estado `PROGRAMADO`. La operación
`PATCH /api/v1/eventos/{id}/cancelar` cambia el estado a `CANCELADO` sin
eliminar el registro; es idempotente y devuelve el evento actualizado. Un
evento cancelado sigue siendo consultable, editable y admite asociación de
participantes. `DELETE /api/v1/eventos/{id}` continúa siendo el borrado
definitivo.

El contrato versionado de la API está en
`src/main/resources/static/api-docs/gestioneventos-v1.yaml`. El perfil `prod`
no permite que Hibernate cree ni actualice el esquema; configura una base de
datos compatible y aplica las migraciones Flyway antes del despliegue. Los
scripts versionados están en `src/main/resources/db/migration`.

La colección de Insomnia actualizada está en
`Documentacion/04-cliente-rest/Insomnia_GestionEventos.json`. Configura allí
`accessToken` después de iniciar sesión como participante. Para el flujo
organizador, inicia `dev` con las variables anteriores, copia sus credenciales
en `organizerUsername` y `organizerPassword`, ejecuta su petición de login y
copia el token resultante en `organizerToken`. El registro público no permite
solicitar ese rol.

Para guardar evidencias manuales en Insomnia: registra e inicia sesión como
participante, copia el token en `accessToken`, comprueba `/auth/me` y ejecuta
la petición de creación marcada como **esperado 403**. Después inicia sesión
con la cuenta de desarrollo, copia el token en `organizerToken`, crea un evento
y usa el id devuelto para actualizarlo y borrarlo. Conserva las respuestas de
éxito y error, pero oculta los tokens y no incluyas contraseñas en capturas.

El resumen de la comprobación HTTP automatizada está en
`Documentacion/04-cliente-rest/Evidencias-autenticacion.md`; no sustituye las
capturas de Insomnia si el docente las solicita expresamente.

El informe breve de decisiones, endpoints y comprobaciones está en
`INFORME-ENTREGA.md`.
