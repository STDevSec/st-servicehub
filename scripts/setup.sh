#!/usr/bin/env bash
# Crea .env con contraseñas aleatorias. No toca un .env existente.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -f .env ]]; then echo ".env ya existe; no se modificó."; exit 0; fi
umask 077
while IFS= read -r line; do
  [[ $line =~ ^[A-Z_]+PASSWORD=$ ]] && line+=$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')
  printf '%s\n' "$line"
done < .env.example > .env
echo ".env creado. Sigue: docker compose up -d --build"
