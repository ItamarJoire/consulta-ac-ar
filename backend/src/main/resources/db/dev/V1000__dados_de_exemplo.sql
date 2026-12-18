-- Dados FICTÍCIOS para desenvolvimento (perfil dev). Não representam entidades reais.
INSERT INTO autoridade_certificadora (id, nome, cnpj, nivel, ac_superior_id, status, uf, site, data_credenciamento, criado_em, atualizado_em) VALUES
('00000000-0000-0000-0000-000000000001', 'AC Raiz do Laboratório', '00000000000191', 'RAIZ', NULL, 'CREDENCIADA', 'DF', 'https://acar.localhost', '2020-01-01', now(), now()),
('00000000-0000-0000-0000-000000000011', 'AC Exemplo Alfa', '11111111000191', 'PRIMEIRO', '00000000-0000-0000-0000-000000000001', 'CREDENCIADA', 'SP', 'https://alfa.example', '2021-03-10', now(), now()),
('00000000-0000-0000-0000-000000000012', 'AC Exemplo Beta', '22222222000191', 'PRIMEIRO', '00000000-0000-0000-0000-000000000001', 'CREDENCIADA', 'RJ', 'https://beta.example', '2021-06-22', now(), now()),
('00000000-0000-0000-0000-000000000013', 'AC Exemplo Gama', '33333333000191', 'PRIMEIRO', '00000000-0000-0000-0000-000000000001', 'SUSPENSA', 'MG', NULL, '2022-02-01', now(), now()),
('00000000-0000-0000-0000-000000000021', 'AC Alfa Digital', '44444444000191', 'SEGUNDO', '00000000-0000-0000-0000-000000000011', 'CREDENCIADA', 'SP', NULL, '2023-05-05', now(), now()),
('00000000-0000-0000-0000-000000000022', 'AC Beta Certificação', '12ABC34501DE35', 'SEGUNDO', '00000000-0000-0000-0000-000000000012', 'EM_CREDENCIAMENTO', 'PR', NULL, NULL, now(), now());

INSERT INTO autoridade_registro (id, nome, cnpj, ac_id, status, uf, municipio, criado_em, atualizado_em) VALUES
('00000000-0000-0000-0000-000000000101', 'AR Centro Brasília', '55555555000191', '00000000-0000-0000-0000-000000000021', 'CREDENCIADA', 'DF', 'Brasília', now(), now()),
('00000000-0000-0000-0000-000000000102', 'AR Paulista', '66666666000191', '00000000-0000-0000-0000-000000000021', 'CREDENCIADA', 'SP', 'São Paulo', now(), now()),
('00000000-0000-0000-0000-000000000103', 'AR Recife Antigo', '77777777000191', '00000000-0000-0000-0000-000000000011', 'DESCREDENCIADA', 'PE', 'Recife', now(), now()),
('00000000-0000-0000-0000-000000000104', 'AR Porto Seguro Digital', '88888888000191', '00000000-0000-0000-0000-000000000012', 'EM_CREDENCIAMENTO', 'BA', 'Porto Seguro', now(), now());
