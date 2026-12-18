#!/bin/sh
# Monta um truststore só com a raiz da AC de laboratório (infra/pki).
# Efeito: a API confia no Keycloak e no PostgreSQL do laboratório e em mais nada.
set -eu
if [ -f /certs/ca.crt ]; then
  rm -f /tmp/truststore.p12  # reinício do contêiner: recria do zero
  keytool -importcert -noprompt -alias acar-lab-raiz -file /certs/ca.crt \
    -keystore /tmp/truststore.p12 -storetype PKCS12 -storepass changeit >/dev/null
  set -- -Djavax.net.ssl.trustStore=/tmp/truststore.p12 -Djavax.net.ssl.trustStorePassword=changeit -Djavax.net.ssl.trustStoreType=PKCS12
fi
exec java "$@" -jar /app/app.jar
