# infrastructure/docker

Cada componente tiene su propio `Dockerfile` en su carpeta. Convenciones:

- Dos etapas: una compila y la otra solo ejecuta.
- El programa no corre como `root`.
- Versiones explícitas en las imágenes base, nunca `latest`.
- Un `.dockerignore` evita copiar `.env` y archivos compilados.
