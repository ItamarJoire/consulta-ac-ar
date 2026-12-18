# 0002. Monólito em camadas, organizado por funcionalidade, na F1

Status: Proposto
Data: 2026-12-18

## Contexto
O sistema tem 3 entidades, cerca de 10 casos de uso e um perfil de carga estimado em 99% leitura. Não há medição ainda. A equipe é uma pessoa.

## Opções consideradas
1. Monólito com um único deploy, pacotes por funcionalidade (`catalogo`, `credenciamento`, `auditoria`).
2. Monólito com pacotes por camada técnica (`controller`, `service`, `repository`).
3. Microsserviços desde o início.

## Decisão
Opção 1. Uma aplicação Spring Boot, um banco, um deploy. Pacotes por funcionalidade preparam a extração de módulos na F2.

## Consequências
- Melhor: simples de rodar, testar e depurar; transação única garante consistência da auditoria.
- Pior: escala só como um todo; acoplamento cresce sem fronteiras verificadas. Já existe um ciclo entre `catalogo` e `credenciamento` (as entidades usam `StatusCredenciamento` e o serviço de credenciamento usa as entidades). Ele é intencional: a F2 começa com ArchUnit acusando esse ciclo.
- Opção 3 rejeitada: rede, consistência eventual e operação distribuída sem nenhuma necessidade medida.

## Impacto em segurança
Uma única superfície de ataque, mais fácil de modelar (STRIDE da F1 no documento de roteiro).

## Como vamos medir
Base de carga da F1 (p95, req/s) registrada em `docs/medicoes.md`; a F4 só extrai serviço com número que justifique.
