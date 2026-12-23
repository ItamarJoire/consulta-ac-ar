# 0001. Registrar decisões de arquitetura em ADR

Status: Proposto
Data: 2026-12-18

## Contexto
O laboratório existe para aprender a decidir. Sem registro, o motivo de cada escolha se perde, e a fase seguinte repete discussões ou desfaz decisões sem saber por quê.

## Opções consideradas
1. ADRs em Markdown no próprio repositório (formato MADR curto).
2. Página de wiki ou documento externo.
3. Não registrar; confiar nos commits.

## Decisão
Opção 1. Cada ADR em `docs/adr/NNNN-titulo.md`, revisado no mesmo pull request que implementa a decisão.

## Consequências
- Melhor: decisão e código evoluem juntos; o histórico do Git mostra quando e por que mudou.
- Pior: exige disciplina; ADR desatualizado engana mais que ADR ausente.
- Monitorar: todo PR que muda arquitetura cita ou cria um ADR.

## Impacto em segurança
ADRs não podem conter segredos, endereços internos reais nem dados pessoais.

## Como vamos medir
Ao fim de cada fase, cada item do diagrama C4 tem pelo menos um ADR que justifica sua existência.
