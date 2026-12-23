# 0004. Padrão BFF: tokens no servidor, cookie HttpOnly no navegador

Status: Proposto
Data: 2026-12-18

## Contexto
O front-end é um SPA. Se o SPA guardar access token, qualquer XSS consegue roubá-lo e usá-lo fora do navegador.

## Opções consideradas
1. BFF: a API faz o fluxo Authorization Code + PKCE como cliente confidencial, guarda os tokens na sessão do servidor e entrega um cookie `HttpOnly; Secure; SameSite=Strict`.
2. SPA como cliente público, token em memória ou `localStorage`, enviado como Bearer.

## Decisão
Opção 1, com proteção CSRF para SPA (cookie `XSRF-TOKEN` lido pelo JS e devolvido no header `X-XSRF-TOKEN`) e sessão de 15 minutos.

## Consequências
- Melhor: o JavaScript nunca vê um token; XSS não consegue exfiltrar credencial reutilizável.
- Pior: a API passa a ter estado (sessão). Para escalar horizontalmente, a sessão precisa ir para um armazenamento compartilhado: é exatamente o uso de Redis previsto na F3.
- Pior: CSRF volta a ser um risco e precisa de proteção explícita (feita).

## Impacto em segurança
Mitiga roubo de token por XSS. Requisição de escrita sem token CSRF recebe 403 (testado).

## Como vamos medir
Teste automatizado: POST sem CSRF retorna 403; cookie de sessão sai com HttpOnly e Secure (verificado no e2e).
