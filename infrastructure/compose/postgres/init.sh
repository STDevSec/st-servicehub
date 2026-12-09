#!/bin/sh
# Una base y un usuario por servicio. Ninguno puede entrar a la base de otro.
set -eu

create_database() {
    psql -v ON_ERROR_STOP=1 -v name="$1" -v password="$2" --username "$POSTGRES_USER" <<'SQL'
CREATE ROLE :"name" LOGIN PASSWORD :'password';
CREATE DATABASE :"name" OWNER :"name";
REVOKE CONNECT ON DATABASE :"name" FROM PUBLIC;
SQL
}

create_database identity "$IDENTITY_DB_PASSWORD"
create_database client "$CLIENT_DB_PASSWORD"
create_database ticket "$TICKET_DB_PASSWORD"
