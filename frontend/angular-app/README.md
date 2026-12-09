# Aplicación web

Angular 22. Con el sistema encendido (`docker compose up -d`), apaga la versión empaquetada y trabaja con recarga automática:

```bash
docker compose stop web
npm ci
npm start                        # http://localhost:4200
npm test -- --watch=false
```

- `auth/`: sesión, guards e interceptor
- `tickets/` y `clients/`: pantallas y el servicio que habla con su API
- `proxy.conf.json`: en desarrollo, dirige `/api` a cada servicio
