-- Menor privilégio para o usuário da aplicação, quando ele existir (no docker-compose existe;
-- nos testes com Testcontainers há um usuário só e este bloco não faz nada).
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'acar_app') THEN
        GRANT USAGE ON SCHEMA public TO acar_app;
        GRANT SELECT, INSERT, UPDATE ON autoridade_certificadora, autoridade_registro TO acar_app;
        GRANT SELECT, INSERT ON evento_auditoria TO acar_app;
    END IF;
END
$$;
