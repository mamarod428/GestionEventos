# Informe de entrega — Gestión de eventos

## Decisiones de diseño

- La API es stateless y utiliza JWT, BCrypt y roles `PARTICIPANTE` y
  `ORGANIZADOR`. El registro público siempre asigna `PARTICIPANTE`.
- Los controladores usan DTOs validados; las respuestas no exponen entidades ni
  hashes de contraseña. CORS permite el origen Angular configurado.
- Flyway versiona el esquema. La migración V3 añade `estado` con valor
  predeterminado `PROGRAMADO`, preservando los eventos ya existentes.
- `PATCH /api/v1/eventos/{id}/cancelar` cambia el evento a `CANCELADO` sin
  borrarlo. La acción es idempotente; un evento cancelado sigue siendo
  consultable, editable y admite asociaciones de participantes. `DELETE`
  permanece como borrado definitivo.
- El contrato OpenAPI versionado describe la API y sus respuestas de
  autenticación, permisos y cancelación.

## Endpoints principales

| Método | Ruta | Uso |
|---|---|---|
| `POST` | `/auth/register` | Registrar participante |
| `POST` | `/auth/login` | Obtener JWT |
| `GET` | `/auth/me` | Consultar usuario autenticado |
| `POST` | `/auth/logout` | Revocar el JWT actual |
| `GET` | `/api/v1/eventos` | Listar eventos |
| `GET` | `/api/v1/eventos/id/{id}` | Consultar por id |
| `GET` | `/api/v1/eventos/nombre/{nombre}` | Consultar por nombre |
| `POST` | `/api/v1/eventos` | Crear evento (`ORGANIZADOR`) |
| `PUT` | `/api/v1/eventos/{id}` | Editar evento (`ORGANIZADOR`) |
| `PATCH` | `/api/v1/eventos/{id}/cancelar` | Cancelar sin borrar (`ORGANIZADOR`) |
| `DELETE` | `/api/v1/eventos/{id}` | Borrar definitivamente (`ORGANIZADOR`) |
| `PUT` | `/api/v1/eventos/agregar-participante/{idEvento}/{idParticipante}` | Asociar participante (`ORGANIZADOR`) |
| `GET`, `POST` | `/api/v1/organizadores` | Consultar y crear organizadores |
| `GET`, `POST` | `/api/v1/participantes` | Consultar y crear participantes |

## Evidencia de pruebas

La suite se ejecuta desde la raíz del proyecto con:

```powershell
.\gradlew.bat clean test
```

Última ejecución de comprobación en la copia de entrega: `BUILD SUCCESSFUL`.

`GestionEventosApplicationTests` verifica registro, roles, CORS, respuestas
OpenAPI, revocación JWT y el ciclo de cancelación (403 para participante,
200 idempotente para organizador, consulta/edición/asociación posterior).
`FlywayLabTest` comprueba el comportamiento de las migraciones. Los resultados
HTTP y MockMvc se detallan en
[`Documentacion/04-cliente-rest/Evidencias-autenticacion.md`](Documentacion/04-cliente-rest/Evidencias-autenticacion.md).

## Repositorio

<https://github.com/mamarod428/GestionEventos>
