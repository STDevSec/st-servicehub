# infrastructure/compose

El archivo [`compose.yaml`](../../compose.yaml) está en la raíz para que baste con `docker compose up -d --build`.

Aquí vive `postgres/init.sh`, que crea una base y un usuario por servicio la **primera** vez que arranca PostgreSQL.

## Reglas

- Las credenciales se leen de `.env`, nunca se escriben en el archivo Compose.
- Los puertos solo se abren en `127.0.0.1`.
- Es para desarrollo local; no representa producción.
- Las personalizaciones van en `compose.override.yaml`, que Git ignora.
