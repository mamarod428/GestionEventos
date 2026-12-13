# Evidencias de autenticación y autorización

Fecha de comprobación: 2026-12-13  
Entorno: perfil `dev`, H2 en memoria, servidor local.  
Cliente de esta ejecución: peticiones HTTP automatizadas y pruebas MockMvc;
los tokens y las contraseñas temporales se han omitido.

> Este documento registra respuestas verificadas por HTTP; no son capturas de
> pantalla de Insomnia. La colección reproducible está en
> [Insomnia_GestionEventos.json](./Insomnia_GestionEventos.json). Si la entrega
> exige capturas de Insomnia, impórtala, ejecuta las mismas peticiones y guarda
> las imágenes con tokens y contraseñas ocultos.

## Flujo de usuario PARTICIPANTE

| Petición | Resultado comprobado |
|---|---|
| `POST /auth/register` con datos de prueba y un campo extra `rol: ORGANIZADOR` | `201 Created`; la respuesta asigna `rol: PARTICIPANTE` y no incluye `passwordHash`. |
| `POST /auth/login` | `200 OK`, tipo `Bearer`; token omitido de estas evidencias. |
| `GET /auth/me` con Bearer | `200 OK`, `rol: PARTICIPANTE`; no incluye `passwordHash`. |
| `GET /api/v1/eventos` sin token | `401 Unauthorized`. |
| `POST /api/v1/eventos` con el token de PARTICIPANTE | `403 Forbidden`, `path: /api/v1/eventos`. |
| `POST /api/v1/organizadores` con el token de PARTICIPANTE | `403 Forbidden`. |

## Flujo de usuario ORGANIZADOR

La cuenta temporal se creó únicamente para esta ejecución local mediante las
variables `DEV_ORGANIZER_*`; su contraseña y token no se guardaron.

| Petición | Resultado comprobado |
|---|---|
| `POST /auth/login` con la cuenta local ORGANIZADOR | `200 OK`, tipo `Bearer`; token omitido. |
| `POST /api/v1/organizadores` con Bearer ORGANIZADOR | `201 Created` (id temporal `9`). |
| `POST /api/v1/eventos` con Bearer ORGANIZADOR | `201 Created` (id temporal `17`, organizador `9`). |
| `PUT /api/v1/eventos/17` con Bearer ORGANIZADOR | `200 OK`. |
| `PATCH /api/v1/eventos/{id}/cancelar` con PARTICIPANTE (MockMvc) | `403 Forbidden`. |
| `PATCH /api/v1/eventos/{id}/cancelar` con ORGANIZADOR (MockMvc) | `200 OK`, estado `CANCELADO`; repetirlo devuelve `200 OK` con el mismo estado. |
| `GET /api/v1/eventos/id/{id}` después de cancelar (MockMvc) | `200 OK`; el evento sigue consultable con estado `CANCELADO`. |
| `PUT /api/v1/eventos/{id}` y asociación de participante después de cancelar (MockMvc) | `200 OK`; el estado sigue siendo `CANCELADO`. |
| `DELETE /api/v1/eventos/17` con Bearer ORGANIZADOR | `204 No Content`. |
| `POST /auth/logout` con el token ORGANIZADOR | `204 No Content`. |
| `GET /auth/me` reutilizando el token revocado | `401 Unauthorized`. |

## CORS y pruebas automatizadas

- Preflight `OPTIONS /auth/login`, origen `http://localhost:4200`: `200 OK`.
- `Access-Control-Allow-Origin`: `http://localhost:4200`.
- Métodos permitidos observados: `GET, POST, PUT, PATCH, DELETE, OPTIONS`.
- Cabeceras de preflight permitidas observadas: `authorization, content-type`.
- `.\gradlew.bat clean test`: `BUILD SUCCESSFUL`.
- `GestionEventosApplicationTests` contrasta respuestas correctas y errores
  con el contrato OpenAPI y prueba CORS, roles, cancelación idempotente,
  consulta, edición y asociación de participantes después de cancelar, y
  revocación del token.

Para repetir la comprobación de forma manual, sigue el flujo de
[Insomnia](./Insomnia_GestionEventos.json) y las instrucciones del
[README del proyecto](../../README.md). No incluyas credenciales ni tokens en
capturas que vayas a entregar.
