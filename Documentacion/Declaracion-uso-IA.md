# Declaración de uso de IA — GestionEventos

## 1. Resumen

| Campo | Respuesta |
|---|---|
| Ejercicio/Proyecto | Tarea 3 — Seguridad JWT en API Gestión de Eventos |
| Alumno | Manuel Amado Rodríguez |
| Fecha | 2026-12-13 |
| ¿Se ha usado IA? | Sí |
| Herramientas | GitHub Copilot |
| Ámbitos de uso | Apoyo para comprender el flujo JWT, depuración de errores, contraste de migraciones Flyway y revisión de documentación |

## 2. Registro de usos materiales

| # | Herramienta y propósito | Resultado usado, modificado o rechazado | Verificación realizada y evidencia | Fuentes o criterio de contraste | Archivo, decisión o prueba afectada |
|---|---|---|---|---|---|
| 1 | GitHub Copilot: consultar el encaje del filtro JWT, validación de firma/exp/`jti` y reglas de autorización en `SecurityFilterChain`. | Se tomaron como base los patrones de Spring Security y `jjwt` para el filtro y los endpoints `/auth/*`, pero se adaptó manualmente el registro para ignorar cualquier rol enviado por el cliente y asignar siempre `PARTICIPANTE` en servidor. | Ejecución de `.\gradlew.bat clean test` y pruebas HTTP en Insomnia de registro, login, `/auth/me`, logout, `401` y `403`. | Enunciado `01-SeguridadJWT.md`, rúbrica y documentación de Spring Security. | `UsuarioServicio.java`, paquete `seguridad/`, `config/SecurityConfig.java` y tests de seguridad. |
| 2 | GitHub Copilot: contrastar la estructura de migraciones Flyway y la configuración del perfil de producción. | Se revisó la sintaxis SQL de las migraciones y las propiedades de `prod` para asegurar que Hibernate no modifique el esquema (`ddl-auto`). Se ajustaron manualmente los nombres y restricciones para cuadrar con las entidades JPA existentes. | Ejecución de `.\gradlew.bat clean test`, `FlywayLabTest` y arranque en perfil `dev`. | Guía de migraciones Flyway del módulo y validación de esquema JPA. | `src/main/resources/db/migration/`, `application-prod.properties`, `FlywayLabTest.java`. |
| 3 | GitHub Copilot: depurar colisiones en datos de prueba y formato homogéneo de respuestas de error `401`/`403`. | Se usó para localizar el origen de las colisiones en `DataInitializer` y unificar el formato JSON de `ApiError` en el handler de seguridad. Se rechazó incluir credenciales fijas en el código y se optó por variables de entorno locales (`DEV_ORGANIZER_*`) solo en `dev`. | Suite completa de tests en verde y comprobación manual de arranque en `dev` con secreto efímero y CRUD autorizado de eventos. | Restricciones únicas de BD, formato `ApiError` del proyecto y requisitos de seguridad del enunciado. | `config/DataInitializer.java`, `application-dev.properties`, `RestSecurityErrorHandler.java`. |
| 4 | GitHub Copilot: revisar la coherencia del contrato OpenAPI, los DTOs y la colección de Insomnia. | Se contrastó que ningún endpoint expusiera entidades ni hashes de contraseña y que los esquemas del YAML coincidieran con los controladores y respuestas de error. Se ajustaron manualmente las descripciones y ejemplos del `README.md`. | Pruebas `MockMvc` de conformidad contra el contrato OpenAPI y recorrido manual completo en Insomnia. | Rúbrica 2026/2027, controladores del proyecto y pruebas web. | `gestioneventos-v1.yaml`, `README.md`, `Insomnia_GestionEventos.json` y tests `MockMvc`. |

## 3. Decisiones técnicas y defensa

Durante el desarrollo se han revisado, validado y asumido las siguientes decisiones clave:

- **Asignación de rol en servidor:** `POST /auth/register` asigna siempre `PARTICIPANTE` y su DTO no expone el campo `rol` para impedir escalada de privilegios desde el cliente.
- **Validación y revocación de JWT:** El filtro verifica firma HMAC-SHA, fecha de expiración (`exp`) y presencia del `jti` en la lista de revocación en memoria. Esta lista cumple el mínimo pedido, asumiendo que se reinicia si se detiene la aplicación (en producción requeriría persistencia en BD o Redis).
- **Seguridad y CORS en `SecurityFilterChain`:** Se habilita CORS restringido al origen configurado (`http://localhost:4200` por defecto), permitiendo preflight `OPTIONS` y las cabeceras `Authorization`, `Content-Type` y `Accept`, manteniendo la API sin estado (*stateless*).
- **Persistencia reproducible con Flyway:** El esquema se versiona mediante scripts SQL en `db/migration`. En el perfil `prod` se impide que Hibernate use `ddl-auto=create` o `update` para evitar pérdidas o alteraciones no controladas de datos reales.
- **Conformidad y pruebas:** Los tests previos del starter siguen pasando tras introducir la capa de seguridad, y las nuevas pruebas `MockMvc` validan tanto flujos autorizados como respuestas de error (`401`/`403`) frente al contrato OpenAPI versionado.

## 4. Declaración

Confirmo que este registro refleja fielmente el uso de herramientas de IA durante la práctica, que comprendo y puedo defender oralmente todo el código, las migraciones y la configuración entregada, y que no se han compartido secretos reales ni datos personales en consultas, documentación o capturas.

- **Firma:** Manuel Amado Rodríguez
- **Fecha:** 13/12/2026