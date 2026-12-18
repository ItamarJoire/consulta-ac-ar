# 0008. Busca por nome com índice trigram no PostgreSQL

Status: Proposto
Data: 2026-12-18

## Contexto
A busca pública por trecho do nome (`LIKE '%termo%'`) é o caso de uso mais frequente. Índice B-tree comum não ajuda em busca por substring.

## Opções consideradas
1. Extensão `pg_trgm` com índice GIN em `lower(nome)`.
2. Elasticsearch ou OpenSearch.
3. Full-text search do PostgreSQL (`tsvector`).

## Decisão
Opção 1. Curingas digitados pelo usuário (`%`, `_`) são escapados; o tamanho de página é limitado a 50.

## Consequências
- Melhor: nenhum sistema novo; consistência imediata com a escrita.
- Pior: sem relevância, sinônimos nem tolerância a acento. Se a medição mostrar necessidade, a opção 3 vem antes da 2.

## Impacto em segurança
Menos um sistema para expor e proteger. Mitiga DoS por consulta cara (curinga escapado, paginação limitada).

## Como vamos medir
`EXPLAIN ANALYZE` da busca com 100 mil registros sintéticos deve usar o índice; p95 da busca na base de carga da F1.
