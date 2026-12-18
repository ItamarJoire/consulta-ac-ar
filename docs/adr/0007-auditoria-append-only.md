# 0007. Auditoria append-only na mesma transação

Status: Proposto
Data: 2026-12-18

## Contexto
Mudanças de status de AC/AR têm efeito jurídico. É preciso provar quem mudou, quando e por quê, e impedir que alguém apague o rastro.

## Opções consideradas
1. Tabela `evento_auditoria` gravada pelo serviço na mesma transação da alteração (`Propagation.MANDATORY`), imutável por trigger e por permissão.
2. Hibernate Envers.
3. Change Data Capture (Debezium) para um log externo.

## Decisão
Opção 1.

## Consequências
- Melhor: atomicidade (ou grava os dois, ou nenhum); formato sob nosso controle; defesa em três camadas (código sem update, permissão do banco, trigger).
- Pior: o DBA (superusuário) ainda pode desligar o trigger. Para não repúdio forte seria preciso encadear hashes ou enviar para armazenamento externo imutável: exercício da F5/F6.
- Opção 3 fica para a F4, quando os eventos precisarem sair do monólito.

## Impacto em segurança
Mitiga Repudiation e parte de Tampering. O histórico público não expõe o autor.

## Como vamos medir
Teste de integração: UPDATE e DELETE na tabela falham com "append-only"; toda escrita gera exatamente um evento.
