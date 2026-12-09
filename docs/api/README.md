# Contratos de API

> **Contratos:** [identity](identity-service.yaml) · [client](client-service.yaml) · [ticket](ticket-service.yaml)

Este directorio contiene los contratos **OpenAPI** de cada servicio. El contrato es el acuerdo entre el
equipo que **produce** la API y los equipos que la **consumen** (frontend u otros servicios).

## Convenciones

- Un archivo por servicio: `<servicio>.yaml` (p. ej. `ticket-service.yaml`).
- OpenAPI 3.1.
- Rutas en plural y en inglés, con prefijo común: `/api/v1/<recurso>` (p. ej. `/api/v1/tickets`).
- JSON en `camelCase`.
- Errores en formato *Problem Details* (RFC 9457).
- Toda operación declara su requisito de seguridad (token y roles).

## Flujo recomendado (*contract-first*)

1. Definir o modificar el contrato en este directorio como parte de la spec.
2. Revisarlo con los equipos consumidores **antes** de implementar.
3. Implementar el servicio respetando el contrato.
4. Verificar con pruebas que el servicio cumple el contrato.

## Cambios de contrato

- Un cambio **compatible** (añadir un campo opcional, un endpoint nuevo) se declara en el PR.
- Un cambio **incompatible** (eliminar o renombrar campos, cambiar tipos o códigos de respuesta) requiere
  acuerdo con los consumidores y, si afecta a varios equipos, un ADR.
