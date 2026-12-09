# SPEC: implementación de referencia

| Campo | Valor |
|---|---|
| **Servicios** | identity, client, ticket y frontend |
| **Estado** | En revisión |
| **Última actualización** | 2026-12-08 |

## INTENT

Como **estudiante**, quiero **ver el sistema terminado y funcionando**, para **comparar mi solución**.

## SPEC

**Incluye:** iniciar sesión, administrar clientes, crear y atender tickets, y comentar.

**No incluye:** registro de usuarios, recuperar contraseña, proyectos, notificaciones, archivos adjuntos ni paginación.

| Regla | Descripción |
|---|---|
| RN-1 | Una persona cliente solo ve y usa los tickets de su organización. Uno ajeno responde 404 |
| RN-2 | El cliente y el autor salen del token, no de la petición. El personal sí elige el cliente |
| RN-3 | Abierto → En atención → Resuelto → Cerrado. Un ticket resuelto puede volver a atenderse |
| RN-4 | Solo el personal administra clientes, toma tickets y cambia estados |
| RN-5 | Un cliente inexistente o inactivo no puede recibir tickets nuevos |

**Contratos:** [`docs/api`](../../api/README.md).

## VERIFY

| Criterio de aceptación | Prueba |
|---|---|
| Dado un ticket sin título, cuando se envía, entonces responde 400 y no se guarda | `TicketApiTest` |
| Dado un ticket ajeno, cuando una persona cliente lo pide, entonces responde 404 | `TicketApiTest` |
| Dado un cambio de estado inválido, cuando se pide, entonces responde 409 | `TicketStatusTest`, `TicketApiTest` |
| Dado que Client Service no responde, cuando se crea un ticket, entonces responde 503 | `ClientGatewayTest` |
| Dado un correo de cliente repetido, cuando se guarda, entonces responde 409 | `ClientApiTest` |
| Dados un correo o una contraseña incorrectos, entonces la respuesta es la misma | `AuthApiTest` |
| Dado el sistema encendido, entonces el recorrido completo funciona | `scripts/smoke-test.sh` |
