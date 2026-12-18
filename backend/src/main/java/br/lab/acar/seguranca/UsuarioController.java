package br.lab.acar.seguranca;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Diz ao front-end quem está logado e com quais papéis, sem expor token algum. */
@RestController
class UsuarioController {

    record Usuario(boolean autenticado, String nome, List<String> papeis) {
    }

    @GetMapping("/api/me")
    Usuario eu(Authentication auth, CsrfToken csrf) {
        csrf.getToken(); // garante que o cookie XSRF-TOKEN seja emitido para o SPA
        if (auth == null || !(auth.getPrincipal() instanceof OidcUser oidc)) {
            return new Usuario(false, null, List.of());
        }
        List<String> papeis = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .sorted()
                .toList();
        return new Usuario(true, oidc.getPreferredUsername(), papeis);
    }
}
