#!/bin/sh
# O PostgreSQL exige que a chave privada pertença ao usuário postgres e tenha permissão 600.
# Copiamos certificado e chave montados para dentro do contêiner e ajustamos o dono.
set -eu
install -o postgres -g postgres -m 600 /certs/postgres.key /var/lib/postgresql/server.key
install -o postgres -g postgres -m 644 /certs/postgres-cadeia.crt /var/lib/postgresql/server.crt
exec docker-entrypoint.sh postgres \
  -c ssl=on \
  -c ssl_cert_file=/var/lib/postgresql/server.crt \
  -c ssl_key_file=/var/lib/postgresql/server.key \
  -c ssl_min_protocol_version=TLSv1.3 \
  -c hba_file=/etc/postgresql/pg_hba.conf \
  -c password_encryption=scram-sha-256
