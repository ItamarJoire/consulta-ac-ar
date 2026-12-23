package br.lab.acar.seguranca;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * A API funciona como BFF (Backend for Frontend): faz o login OIDC no Keycloak
 * (Authorization Code + PKCE), guarda os tokens na sessão do servidor e entrega ao
 * navegador só um cookie de sessão HttpOnly. O JavaScript nunca vê um token. Ver ADR 0004.
 */
@Configuration
@EnableMethodSecurity
class SegurancaConfig {

    static final String PAPEIS_CLAIM = "roles";
    static final Set<String> PAPEIS_CONHECIDOS = Set.of("OPERADOR", "GESTOR", "AUDITOR");

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, ClientRegistrationRepository clientes) throws Exception {
        OidcClientInitiatedLogoutSuccessHandler logoutNoKeycloak = new OidcClientInitiatedLogoutSuccessHandler(clientes);
        logoutNoKeycloak.setPostLogoutRedirectUri("{baseUrl}/");

        http
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.GET, "/api/public/**", "/api/me").permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2Login(login -> login
                        .defaultSuccessUrl("/", true)
                        .userInfoEndpoint(u -> u.userAuthoritiesMapper(mapeadorDePapeis())))
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(logoutNoKeycloak))
                // Proteção CSRF para SPA: token em cookie legível pelo JS, devolvido no header X-XSRF-TOKEN.
                .csrf(csrf -> csrf.spa())
                // Na API, quem não está autenticado recebe 401, não um redirect para a tela de login.
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
                .headers(h -> h
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                        .httpStrictTransportSecurity(hsts -> hsts.maxAgeInSeconds(31536000).includeSubDomains(true)));
        return http.build();
    }

    /** Converte a claim "roles" do ID token do Keycloak em ROLE_OPERADOR, ROLE_GESTOR, ROLE_AUDITOR. */
    static GrantedAuthoritiesMapper mapeadorDePapeis() {
        return autoridades -> {
            Set<GrantedAuthority> resultado = new HashSet<>(autoridades);
            for (GrantedAuthority a : autoridades) {
                if (a instanceof OidcUserAuthority oidc) {
                    Object claim = oidc.getIdToken().getClaims().get(PAPEIS_CLAIM);
                    if (claim instanceof Collection<?> papeis) {
                        papeis.stream()
                                .map(String::valueOf)
                                .filter(PAPEIS_CONHECIDOS::contains)
                                .map(p -> new SimpleGrantedAuthority("ROLE_" + p))
                                .forEach(resultado::add);
                    }
                }
            }
            return List.copyOf(resultado);
        };
    }
}
