# 0003. Identidade com Keycloak (OIDC) e MFA

Status: Proposto
Data: 2026-12-18

## Contexto
A escrita é restrita a três papéis (OPERADOR, GESTOR, AUDITOR) e altera dados com efeito jurídico. Precisamos de login forte, MFA, bloqueio contra força bruta e trilha de quem fez o quê.

## Opções consideradas
1. Keycloak como provedor OIDC.
2. Login próprio com Spring Security (usuário e senha no nosso banco).
3. Provedor externo de governo (ex.: gov.br) já na F1.

## Decisão
Opção 1. Realm `acar`, papéis de realm, TOTP obrigatório (SHA-256) no primeiro acesso, política de senha com 12 caracteres e proteção contra força bruta. A claim `roles` vai no ID token para a API mapear em `ROLE_*`.

## Consequências
- Melhor: não guardamos senha; MFA, bloqueio e recuperação vêm prontos; padrão OIDC permite trocar o provedor depois.
- Pior: mais um contêiner com banco próprio para operar e proteger; o console de administração é uma superfície sensível (exposto só em 127.0.0.1:8081).
- Opção 3 fica como exercício: federar o Keycloak com outro provedor sem mudar a API.

## Impacto em segurança
Mitiga Spoofing e Elevation of privilege. Risco novo: comprometer o Keycloak compromete todos os papéis.

## Como vamos medir
Testes de integração negativos por papel; teste e2e de login com TOTP.
