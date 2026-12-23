# 0005. TLS 1.3 terminado no Nginx, com TLS também até o banco

Status: Proposto
Data: 2026-12-18

## Contexto
Precisamos de HTTPS desde o primeiro dia e queremos estudar TLS a fundo. Há três saltos de rede: navegador→borda, borda→serviços, serviços→banco.

## Opções consideradas
1. Nginx como único ponto exposto, terminando TLS 1.3; tráfego interno borda→API e borda→Keycloak em HTTP na rede do compose; API e Keycloak→PostgreSQL com TLS `verify-full`.
2. TLS só na borda, banco sem TLS.
3. TLS em todos os saltos, incluindo borda→serviços (mTLS).

## Decisão
Opção 1. Certificados emitidos por uma AC de laboratório com dois níveis (raiz → intermediária → servidor), gerada por `infra/pki/gerar-ac-lab.sh`. Somente TLS 1.3, HSTS de 1 ano, session tickets desligados. O PostgreSQL só aceita conexões `hostssl` com SCRAM.

## Consequências
- Melhor: um único lugar com certificado público; dados sensíveis (senhas, auditoria) nunca trafegam em claro até o banco.
- Pior: a rede interna borda→serviços ainda é zona de confiança implícita. A F4 corrige com mTLS.
- Pior: TLS 1.3 apenas exclui clientes antigos; aceitável para um laboratório.

## Impacto em segurança
Mitiga Information disclosure em trânsito. A API confia só na raiz do laboratório (truststore próprio), não em todas as ACs públicas.

## Como vamos medir
`openssl s_client` mostra TLS 1.3 e cadeia válida; `curl --tls-max 1.2` é recusado (verificado no e2e).
