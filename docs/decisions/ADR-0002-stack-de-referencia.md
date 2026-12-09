# ADR-0002: Tecnologías de la implementación de referencia

- **Estado:** Propuesto (se acepta al integrar el Pull Request)
- **Fecha:** 2026-12-08
- **Autores:** STDevSec Academy
- **Issue relacionada:** N/A

## Contexto

`main` debe mostrar el sistema funcionando, como referencia para los talleres. Para construirlo hay que cerrar las [decisiones pendientes](../architecture/technical-decisions-pending.md).

## Decisión

| ID | Decisión |
|---|---|
| D1–D2 | Java 25 (LTS) y Spring Boot 4.2 |
| D3–D4 | Angular 22 y Node.js 24 |
| D5 | PostgreSQL 18 y Flyway; un contenedor, con base y usuario distintos por servicio |
| D6 | Maven Wrapper en cada servicio y npm |
| D7 | JWT firmado con RSA. Identity publica la llave pública y los demás servicios comprueban el token |
| D8 | Roles en el token y revisión del dueño en cada servicio |
| D9 | Contrato escrito a mano en `docs/api/`. Sin generar documentación desde el código por ahora |
| D10 | Prefijo `/api/v1` |
| D11 | JUnit, Testcontainers y Vitest |
| D12 | Un `Jenkinsfile` por componente |
| D13 | Sin API Gateway. El nginx que entrega la pantalla también dirige las peticiones, y así no hace falta CORS |
| D14 | Problem Details, con `errors` para los campos inválidos |

## Alternativas consideradas

Están en [decisiones pendientes](../architecture/technical-decisions-pending.md). Se siguió la recomendación de cada una, salvo D13: se adelantó el nginx previsto para la semana 4.

## Consecuencias

**Positivas:** un solo comando levanta todo, y cada servicio se prueba y construye por separado.

**Negativas / riesgos:**

- La llave de firma vive en memoria: al reiniciar Identity hay que volver a iniciar sesión, y no admite varias instancias.
- El token vive en la memoria del navegador: al recargar la página hay que volver a entrar.
- Salir no invalida el token; deja de servir cuando vence.
- El límite de intentos de inicio de sesión está en nginx. Los puertos 8081 a 8083 no lo tienen y solo se abren en tu computadora.
- Los listados devuelven un máximo fijo, sin paginación.
- Es HTTP sin cifrar y con personas de prueba: no se publica en internet así.
