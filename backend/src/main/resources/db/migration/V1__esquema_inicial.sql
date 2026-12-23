-- Esquema da F1. Regras de negócio críticas também viram constraints:
-- defesa em profundidade, porque o banco é a última linha.

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE autoridade_certificadora (
    id                  uuid PRIMARY KEY,
    nome                varchar(200) NOT NULL,
    cnpj                varchar(14)  NOT NULL CHECK (cnpj ~ '^[0-9A-Z]{12}[0-9]{2}$'),
    nivel               varchar(10)  NOT NULL CHECK (nivel IN ('RAIZ', 'PRIMEIRO', 'SEGUNDO')),
    ac_superior_id      uuid REFERENCES autoridade_certificadora (id),
    status              varchar(20)  NOT NULL CHECK (status IN ('EM_CREDENCIAMENTO', 'CREDENCIADA', 'SUSPENSA', 'DESCREDENCIADA', 'EXTINTA')),
    uf                  varchar(2)   NOT NULL,
    site                varchar(300) CHECK (site IS NULL OR site LIKE 'https://%'),
    data_credenciamento date,
    criado_em           timestamptz  NOT NULL,
    atualizado_em       timestamptz  NOT NULL,
    versao              bigint       NOT NULL DEFAULT 0,
    CONSTRAINT ck_ac_hierarquia CHECK (
        (nivel = 'RAIZ' AND ac_superior_id IS NULL) OR (nivel <> 'RAIZ' AND ac_superior_id IS NOT NULL)
    )
);

-- Só existe uma AC Raiz.
CREATE UNIQUE INDEX ux_ac_raiz_unica ON autoridade_certificadora (nivel) WHERE nivel = 'RAIZ';
-- CNPJ único entre as entidades que não estão em status terminal.
CREATE UNIQUE INDEX ux_ac_cnpj_ativo ON autoridade_certificadora (cnpj) WHERE status NOT IN ('DESCREDENCIADA', 'EXTINTA');
-- Busca por trecho do nome (LIKE '%termo%') usando índice trigram (ADR 0008).
CREATE INDEX ix_ac_nome_trgm ON autoridade_certificadora USING gin (lower(nome) gin_trgm_ops);
CREATE INDEX ix_ac_uf_status ON autoridade_certificadora (uf, status);
CREATE INDEX ix_ac_superior ON autoridade_certificadora (ac_superior_id);

CREATE TABLE autoridade_registro (
    id            uuid PRIMARY KEY,
    nome          varchar(200) NOT NULL,
    cnpj          varchar(14)  NOT NULL CHECK (cnpj ~ '^[0-9A-Z]{12}[0-9]{2}$'),
    ac_id         uuid         NOT NULL REFERENCES autoridade_certificadora (id),
    status        varchar(20)  NOT NULL CHECK (status IN ('EM_CREDENCIAMENTO', 'CREDENCIADA', 'SUSPENSA', 'DESCREDENCIADA', 'EXTINTA')),
    uf            varchar(2)   NOT NULL,
    municipio     varchar(120) NOT NULL,
    criado_em     timestamptz  NOT NULL,
    atualizado_em timestamptz  NOT NULL,
    versao        bigint       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX ux_ar_cnpj_ativo ON autoridade_registro (cnpj) WHERE status NOT IN ('DESCREDENCIADA', 'EXTINTA');
CREATE INDEX ix_ar_nome_trgm ON autoridade_registro USING gin (lower(nome) gin_trgm_ops);
CREATE INDEX ix_ar_uf_status ON autoridade_registro (uf, status);
CREATE INDEX ix_ar_ac ON autoridade_registro (ac_id);

CREATE TABLE evento_auditoria (
    id              uuid PRIMARY KEY,
    tipo_entidade   varchar(10)   NOT NULL CHECK (tipo_entidade IN ('AC', 'AR')),
    entidade_id     uuid          NOT NULL,
    acao            varchar(30)   NOT NULL,
    status_anterior varchar(20),
    status_novo     varchar(20),
    motivo          varchar(1000),
    autor           varchar(200)  NOT NULL,
    ocorrido_em     timestamptz   NOT NULL
);

CREATE INDEX ix_evento_entidade ON evento_auditoria (entidade_id, ocorrido_em DESC);
CREATE INDEX ix_evento_data ON evento_auditoria (ocorrido_em DESC);

-- Trilha append-only: mesmo um usuário com permissão de UPDATE/DELETE é barrado.
CREATE FUNCTION impedir_alteracao_auditoria() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'evento_auditoria é append-only: % não é permitido', TG_OP;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tg_evento_auditoria_imutavel
    BEFORE UPDATE OR DELETE ON evento_auditoria
    FOR EACH ROW EXECUTE FUNCTION impedir_alteracao_auditoria();

CREATE TRIGGER tg_evento_auditoria_sem_truncate
    BEFORE TRUNCATE ON evento_auditoria
    FOR EACH STATEMENT EXECUTE FUNCTION impedir_alteracao_auditoria();
