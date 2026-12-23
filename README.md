# Consulta AC/AR · Laboratório de arquitetura

Sistema de consulta de Autoridades Certificadoras (AC) e Autoridades de Registro (AR) no modelo da ICP-Brasil, usado como laboratório para evoluir uma arquitetura em seis fases, do monólito ao Kubernetes, com foco em segurança, escalabilidade e trade-offs.

> Os dados de exemplo são fictícios e as regras de negócio são uma simplificação para estudo.

Documento de arquitetura e roteiro: regras de negócio, C4, roadmap F1–F6, trilha de TLS e exercícios (Claude Doc do projeto).

## Fase atual: F1, monólito seguro

```
navegador ──HTTPS (TLS 1.3)──► Nginx ──► / ........ SPA React (estático)
                                     ├─► /api ..... API Spring Boot (BFF) ──TLS verify-full──► PostgreSQL 16
                                     └─► /auth .... Keycloak (OIDC + MFA) ──TLS verify-full──┘
```

| Pasta | Conteúdo |
| --- | --- |
| `backend/` | Java 21, Spring Boot 4, JPA, Flyway, Spring Security (OIDC client, BFF), testes com Testcontainers |
| `frontend/` | React 19 + TypeScript, Vite |
| `infra/pki/` | Script que cria a AC de laboratório (raiz → intermediária → servidores) |
| `infra/nginx/` | Proxy reverso com TLS 1.3, HSTS e CSP; build do SPA |
| `infra/keycloak/` | Realm `acar`: papéis, cliente `acar-bff` com PKCE, MFA obrigatório |
| `infra/postgres/` | Usuários com menor privilégio, `pg_hba` só com TLS |
| `docs/adr/` | Decisões de arquitetura (0001 a 0008) |
| `carga/` | Roteiro k6 da medição base |

## Como rodar

Pré-requisitos: Docker com Compose, OpenSSL e um shell bash (no Windows, Git Bash ou WSL).

```bash
# 1. Crie a AC de laboratório e os certificados (ficam em infra/pki/saida, fora do Git)
./infra/pki/gerar-ac-lab.sh

# 2. Crie o .env e preencha TODAS as senhas (ex.: openssl rand -hex 16)
cp .env.example .env

# 3. Suba tudo
docker compose up --build
```

4. Faça o sistema confiar na raiz do laboratório, para o navegador aceitar o HTTPS:
   - Windows: `certutil -user -addstore Root infra\pki\saida\ca.crt` (remova depois com `certmgr.msc`)
   - macOS: `sudo security add-trusted-cert -d -r trustRoot -k /Library/Keychains/System.keychain infra/pki/saida/ca.crt`
   - Linux: copie para `/usr/local/share/ca-certificates/acar-lab.crt` e rode `sudo update-ca-certificates`
5. Abra https://acar.localhost. Chrome e Firefox resolvem `*.localhost` para 127.0.0.1; para outras ferramentas, adicione `127.0.0.1 acar.localhost` ao arquivo hosts.
6. Clique em "Entrar" e use `operador`, `gestor` ou `auditor` com a senha `LAB_USERS_PASSWORD` do `.env`. No primeiro acesso o Keycloak pede nova senha e o cadastro do TOTP (Google Authenticator, Aegis, etc.; algoritmo SHA-256).

Console do Keycloak: http://localhost:8081/auth/admin (só no loopback; usuário `admin`, senha `KEYCLOAK_ADMIN_PASSWORD`).

## Testes

```bash
cd backend && mvn test      # 35 testes: domínio, segurança por papel, CSRF, SQL injection, auditoria imutável
cd frontend && npm ci && npm test && npm run build
```

Os testes de integração sobem um PostgreSQL real com Testcontainers (precisam de Docker).

## API

| Método | Caminho | Acesso |
| --- | --- | --- |
| GET | `/api/public/acs?nome=&cnpj=&uf=&status=&nivel=&page=&size=` | público |
| GET | `/api/public/acs/{id}` (cadeia, subordinadas, ARs) | público |
| GET | `/api/public/ars?nome=&cnpj=&uf=&status=` | público |
| GET | `/api/public/acs/{id}/historico` | público (sem autor) |
| POST, PUT | `/api/acs`, `/api/acs/{id}`, `/api/ars`, `/api/ars/{id}` | OPERADOR |
| POST | `/api/acs/{id}/status`, `/api/ars/{id}/status` (com motivo) | GESTOR |
| GET | `/api/auditoria` | AUDITOR |
| GET | `/api/me` | público |

Erros seguem a RFC 9457 (Problem Details). Escritas exigem o header `X-XSRF-TOKEN`.

## Exercícios da F1

- [ ] Exercício 0: validar as regras de negócio com o processo real do ITI e ajustar domínio e testes.
- [ ] Inspecionar o handshake: `openssl s_client -connect 127.0.0.1:443 -servername acar.localhost -CAfile infra/pki/saida/ca.crt` e capturar com Wireshark. Por que não dá para ver o conteúdo?
- [ ] Tentar `curl --tls-max 1.2` e explicar a recusa. Ligar TLS 1.2 e comparar o handshake (1 RTT vs 2 RTT).
- [ ] Revogar: emitir um certificado novo, trocar no Nginx e pensar em como um cliente saberia que o antigo não vale mais (CRL, OCSP).
- [ ] Conectar no banco como `acar_app` e tentar `DROP TABLE` e `DELETE FROM evento_auditoria`.
- [ ] Tentar escrita sem login, sem CSRF, com papel errado e com sessão expirada; registrar o que acontece.
- [ ] Rodar `carga/busca-publica.js` com k6 e preencher a linha da F1 em `docs/medicoes.md`.
- [ ] Ler os ADRs, discordar de pelo menos um e reescrevê-lo com status Aceito ou Substituído.
