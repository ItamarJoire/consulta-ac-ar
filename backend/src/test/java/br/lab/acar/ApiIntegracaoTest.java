package br.lab.acar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.OidcLoginRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Testes de ponta a ponta da API com PostgreSQL real (Testcontainers) e dados do perfil dev.
 * Cobrem o caminho feliz e, principalmente, os testes negativos de segurança.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "dev"})
@Testcontainers
@Import(OidcDeTesteConfig.class)
class ApiIntegracaoTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    static final String AC_ALFA = "00000000-0000-0000-0000-000000000011";
    static final String AC_GAMA_SUSPENSA = "00000000-0000-0000-0000-000000000013";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    static OidcLoginRequestPostProcessor usuario(String nome, String papel) {
        return oidcLogin()
                .idToken(t -> t.claim("preferred_username", nome))
                .authorities(new SimpleGrantedAuthority("ROLE_" + papel));
    }

    @Test
    void buscaPublicaNaoExigeLogin() throws Exception {
        mvc.perform(get("/api/public/acs").param("nome", "exemplo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void buscaFiltraPorUfEStatus() throws Exception {
        mvc.perform(get("/api/public/ars").param("uf", "SP").param("status", "CREDENCIADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].nome").value("AR Paulista"));
    }

    @Test
    void tamanhoDePaginaEhLimitado() throws Exception {
        mvc.perform(get("/api/public/acs").param("size", "10000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanho").value(50));
    }

    @Test
    void tentativaDeSqlInjectionNaBuscaNaoRetornaNada() throws Exception {
        mvc.perform(get("/api/public/acs").param("nome", "' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void curingaDoLikeDigitadoPeloUsuarioEhTratadoComoTexto() throws Exception {
        mvc.perform(get("/api/public/acs").param("nome", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void detalheMostraCadeiaESubordinadas() throws Exception {
        mvc.perform(get("/api/public/acs/" + AC_ALFA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cadeia[0].nivel").value("RAIZ"))
                .andExpect(jsonPath("$.subordinadas[0].nome").value("AC Alfa Digital"));
    }

    @Test
    void escritaSemLoginRecebe401() throws Exception {
        mvc.perform(post("/api/acs").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void escritaSemTokenCsrfRecebe403() throws Exception {
        mvc.perform(post("/api/acs").with(usuario("op", "OPERADOR"))
                        .contentType(MediaType.APPLICATION_JSON).content(novaAc("11111111000191")))
                .andExpect(status().isForbidden());
    }

    @Test
    void auditorNaoPodeCadastrar() throws Exception {
        mvc.perform(post("/api/acs").with(usuario("aud", "AUDITOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(novaAc("99999999000191")))
                .andExpect(status().isForbidden());
    }

    @Test
    void operadorCadastraEGeraAuditoria() throws Exception {
        long antes = contarEventos();
        mvc.perform(post("/api/acs").with(usuario("operador1", "OPERADOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(novaAc("99999999000191")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
        assertThat(contarEventos()).isEqualTo(antes + 1);
        assertThat(jdbc.queryForObject("select autor from evento_auditoria order by ocorrido_em desc limit 1",
                String.class)).startsWith("operador1");
    }

    @Test
    void cnpjInvalidoRecebe422ComProblemDetail() throws Exception {
        mvc.perform(post("/api/acs").with(usuario("op", "OPERADOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(novaAc("11111111000199")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Regra de negócio violada"));
    }

    @Test
    void operadorNaoPodeMudarStatus() throws Exception {
        mvc.perform(post("/api/acs/" + AC_GAMA_SUSPENSA + "/status").with(usuario("op", "OPERADOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(mudanca("CREDENCIADA")))
                .andExpect(status().isForbidden());
    }

    @Test
    void gestorNaoDescredenciaAcComSubordinadasCredenciadas() throws Exception {
        mvc.perform(post("/api/acs/" + AC_ALFA + "/status").with(usuario("gestor", "GESTOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(mudanca("DESCREDENCIADA")))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void gestorReativaAcSuspensaEHistoricoPublicoMostra() throws Exception {
        mvc.perform(post("/api/acs/" + AC_GAMA_SUSPENSA + "/status").with(usuario("gestor", "GESTOR")).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(mudanca("CREDENCIADA")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/public/acs/" + AC_GAMA_SUSPENSA + "/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statusNovo").value("CREDENCIADA"))
                .andExpect(jsonPath("$[0].autor").doesNotExist());
    }

    @Test
    void trilhaDeAuditoriaNaoPodeSerAlteradaNemNoBanco() {
        jdbc.update("insert into evento_auditoria (id, tipo_entidade, entidade_id, acao, autor, ocorrido_em) "
                + "values (gen_random_uuid(), 'AC', gen_random_uuid(), 'TESTE', 'teste', now())");
        assertThatThrownBy(() -> jdbc.update("update evento_auditoria set autor = 'invasor'"))
                .hasMessageContaining("append-only");
        assertThatThrownBy(() -> jdbc.update("delete from evento_auditoria"))
                .hasMessageContaining("append-only");
    }

    @Test
    void auditoriaSoParaAuditor() throws Exception {
        mvc.perform(get("/api/auditoria").with(usuario("gestor", "GESTOR"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/auditoria").with(usuario("aud", "AUDITOR"))).andExpect(status().isOk());
    }

    @Test
    void meInformaUsuarioAnonimo() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(false));
    }

    private long contarEventos() {
        return jdbc.queryForObject("select count(*) from evento_auditoria", Long.class);
    }

    private static String novaAc(String cnpj) {
        return """
                {"nome":"AC Nova","cnpj":"%s","nivel":"SEGUNDO","acSuperiorId":"%s","uf":"GO"}
                """.formatted(cnpj, AC_ALFA);
    }

    private static String mudanca(String novoStatus) {
        return """
                {"status":"%s","motivo":"Decisão registrada no processo de teste"}
                """.formatted(novoStatus);
    }
}
