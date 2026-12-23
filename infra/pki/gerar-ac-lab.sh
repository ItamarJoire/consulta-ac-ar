#!/usr/bin/env bash
# Cria uma AC de laboratório com dois níveis, como na ICP-Brasil em miniatura:
#   AC Raiz (offline na vida real) -> AC Intermediária -> certificados de servidor.
# Saída em infra/pki/saida (fora do Git). Rode de novo para recriar tudo.
set -euo pipefail
cd "$(dirname "$0")"
OUT=saida
rm -rf "$OUT" && mkdir -p "$OUT"
cd "$OUT"

# 1. Raiz: chave EC P-384, validade longa, Basic Constraints CA:TRUE e pathlen:1.
openssl ecparam -name secp384r1 -genkey -noout -out raiz.key
openssl req -x509 -new -key raiz.key -sha384 -days 3650 -subj "/C=BR/O=Laboratorio AC-AR/CN=AC Raiz do Laboratorio" \
  -addext "basicConstraints=critical,CA:TRUE,pathlen:1" -addext "keyUsage=critical,keyCertSign,cRLSign" \
  -addext "subjectKeyIdentifier=hash" -out ca.crt

# 2. Intermediária: assinada pela raiz, pathlen:0 (só emite certificados finais).
openssl ecparam -name prime256v1 -genkey -noout -out intermediaria.key
openssl req -new -key intermediaria.key -subj "/C=BR/O=Laboratorio AC-AR/CN=AC Intermediaria do Laboratorio" -out intermediaria.csr
openssl x509 -req -in intermediaria.csr -CA ca.crt -CAkey raiz.key -CAcreateserial -sha384 -days 1825 \
  -extfile <(printf "basicConstraints=critical,CA:TRUE,pathlen:0\nkeyUsage=critical,keyCertSign,cRLSign\nsubjectKeyIdentifier=hash\nauthorityKeyIdentifier=keyid") \
  -out intermediaria.crt

# 3. Certificados de servidor: validade curta (90 dias), SAN obrigatório, uso só serverAuth.
emitir() {
  local nome=$1 san=$2
  openssl ecparam -name prime256v1 -genkey -noout -out "$nome.key"
  openssl req -new -key "$nome.key" -subj "/C=BR/O=Laboratorio AC-AR/CN=$nome" -out "$nome.csr"
  openssl x509 -req -in "$nome.csr" -CA intermediaria.crt -CAkey intermediaria.key -CAcreateserial -sha256 -days 90 \
    -extfile <(printf "basicConstraints=critical,CA:FALSE\nkeyUsage=critical,digitalSignature\nextendedKeyUsage=serverAuth\nsubjectAltName=%s\nauthorityKeyIdentifier=keyid" "$san") \
    -out "$nome.crt"
  # O servidor apresenta folha + intermediária; o cliente só precisa confiar na raiz.
  cat "$nome.crt" intermediaria.crt > "$nome-cadeia.crt"
  rm "$nome.csr"
}
emitir acar.localhost "DNS:acar.localhost,DNS:localhost"
emitir postgres "DNS:postgres"

# Permissões: chaves legíveis só pelo dono. O PostgreSQL recusa chave com permissão aberta.
chmod 600 ./*.key
chmod 644 ./*.crt
rm -f ./*.srl intermediaria.csr

echo "AC de laboratório criada em $(pwd)"
echo "Confira a cadeia: openssl verify -CAfile ca.crt -untrusted intermediaria.crt acar.localhost.crt"
