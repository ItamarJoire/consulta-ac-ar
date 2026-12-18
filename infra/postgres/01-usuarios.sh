#!/bin/sh
# Roda uma única vez, na criação do volume do PostgreSQL.
# Três usuários com papéis separados (menor privilégio, ADR 0006):
#   acar_migrator: dono do banco acar, usado só pelo Flyway para criar e alterar o esquema;
#   acar_app:      usado pela API em tempo de execução; recebe só DML nas tabelas (V2 do Flyway);
#   keycloak:      dono de um banco separado, isolado dos dados do sistema.
set -eu
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  -v migrator_senha="$DB_MIGRATOR_PASSWORD" -v app_senha="$DB_APP_PASSWORD" -v kc_senha="$KEYCLOAK_DB_PASSWORD" <<'SQL'
CREATE ROLE acar_migrator LOGIN PASSWORD :'migrator_senha';
CREATE ROLE acar_app LOGIN PASSWORD :'app_senha';
CREATE ROLE keycloak LOGIN PASSWORD :'kc_senha';
CREATE DATABASE acar OWNER acar_migrator;
CREATE DATABASE keycloak OWNER keycloak;
REVOKE ALL ON DATABASE acar FROM PUBLIC;
REVOKE ALL ON DATABASE keycloak FROM PUBLIC;
GRANT CONNECT ON DATABASE acar TO acar_app;
SQL
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname acar <<'SQL'
ALTER SCHEMA public OWNER TO acar_migrator;
SQL
