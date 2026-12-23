# 0006. Migração de esquema com Flyway e usuário de banco separado

Status: Proposto
Data: 2026-12-18

## Contexto
O esquema precisa evoluir de forma versionada e reproduzível. A aplicação não deve ter poder de alterar ou apagar o esquema em tempo de execução.

## Opções consideradas
1. Flyway, executado com o usuário `acar_migrator` (dono do esquema); a aplicação usa `acar_app`, só com DML.
2. Hibernate `ddl-auto=update`.
3. Scripts manuais.

## Decisão
Opção 1. Hibernate fica em `validate`. `acar_app` recebe SELECT/INSERT/UPDATE nas tabelas de cadastro e só SELECT/INSERT em `evento_auditoria`.

## Consequências
- Melhor: SQL injection na aplicação não consegue dropar tabela nem apagar auditoria.
- Pior: toda tabela nova precisa de GRANT na migração; esquecer quebra a aplicação (falha segura).

## Impacto em segurança
Menor privilégio aplicado ao banco. Mitiga Tampering e Repudiation.

## Como vamos medir
Exercício: conectar como `acar_app` e tentar `DROP TABLE` e `DELETE FROM evento_auditoria`; ambos devem falhar.
