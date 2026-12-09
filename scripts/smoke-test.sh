#!/usr/bin/env bash
# Comprueba el sistema encendido, de la entrada hasta la base. Necesita curl y jq. Crea un ticket de prueba.
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; source .env; set +a
API="http://localhost:${WEB_PORT:-4200}/api/v1"

login() {
  jq -n --arg email "$1" --arg password "$DEMO_PASSWORD" '$ARGS.named' \
    | curl -sf "$API/auth/login" -H 'Content-Type: application/json' -d @- | jq -r .accessToken
}
# uso: check NOMBRE CÓDIGO TOKEN MÉTODO RUTA [JSON]; deja la respuesta en $BODY
check() {
  local output code
  output=$(curl -s -w '\n%{http_code}' -X "$4" "$API$5" -H "Authorization: Bearer $3" \
    -H 'Content-Type: application/json' ${6:+-d "$6"})
  code=${output##*$'\n'}; BODY=${output%$'\n'*}
  [[ $code == "$2" ]] || { echo "FALLÓ: $1 (esperaba $2, llegó $code) $BODY"; exit 1; }
  echo "Bien: $1 ($code)"
}

LUPITA=$(login lupita@example.com); SOL=$(login sol@example.com); SOPORTE=$(login soporte@example.com)

check "Token falso se rechaza" 401 "${LUPITA%.*}.firma-falsa" GET /tickets
check "Sin título se rechaza" 400 "$LUPITA" POST /tickets '{"title":"","description":"x","priority":"LOW"}'
check "Lupita crea un ticket" 201 "$LUPITA" POST /tickets '{"title":"No funciona mi impresora","description":"No prende","priority":"HIGH"}'
ID=$(jq -r .id <<< "$BODY")
check "Lupita ve su ticket" 200 "$LUPITA" GET "/tickets/$ID"
check "Sol no ve el ticket de Lupita" 404 "$SOL" GET "/tickets/$ID"
check "Lupita no ve la lista de clientes" 403 "$LUPITA" GET /clients
check "Lupita no cambia estados" 403 "$LUPITA" PATCH "/tickets/$ID/status" '{"status":"IN_PROGRESS"}'
check "Soporte toma el ticket" 200 "$SOPORTE" PUT "/tickets/$ID/assignee/me"
check "Soporte lo atiende" 200 "$SOPORTE" PATCH "/tickets/$ID/status" '{"status":"IN_PROGRESS"}'
check "No se puede cerrar sin resolver" 409 "$SOPORTE" PATCH "/tickets/$ID/status" '{"status":"CLOSED"}'
check "Soporte comenta" 201 "$SOPORTE" POST "/tickets/$ID/comments" '{"body":"Voy para allá"}'
check "Un cliente inexistente se rechaza" 422 "$SOPORTE" POST /tickets '{"title":"x","description":"x","priority":"LOW","clientId":999999}'
echo "Todo funciona"
