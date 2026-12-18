package br.lab.acar;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

/**
 * Nos testes não há Keycloak. Este cliente OIDC fictício substitui o autoconfigurado,
 * que faria a descoberta do issuer na inicialização.
 */
@TestConfiguration(proxyBeanMethods = false)
class OidcDeTesteConfig {

    @Bean
    ClientRegistrationRepository clientRegistrationRepository() {
        return new InMemoryClientRegistrationRepository(ClientRegistration.withRegistrationId("keycloak")
                .clientId("acar-bff")
                .clientSecret("teste")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("openid", "profile")
                .issuerUri("https://idp.invalid/realms/acar")
                .authorizationUri("https://idp.invalid/auth")
                .tokenUri("https://idp.invalid/token")
                .jwkSetUri("https://idp.invalid/certs")
                .userNameAttributeName("preferred_username")
                .build());
    }
}
