package com.equiprent.security;

import com.equiprent.auth.GoogleIdentityService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import java.io.IOException;
import java.net.URI;
import java.util.Set;

@Configuration(proxyBeanMethods=false)
@ConditionalOnProperty(name="equiprent.auth.google.enabled",havingValue="true")
public class GoogleOAuthConfiguration {
    @Bean
    public ClientRegistrationRepository googleClientRegistration(
            @Value("${equiprent.auth.google.client-id:}") String clientId,
            @Value("${equiprent.auth.google.client-secret:}") String clientSecret) {
        if(clientId.isBlank()||clientSecret.isBlank()) throw new IllegalStateException("Google client credentials are required.");
        var registration=CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(clientId).clientSecret(clientSecret)
                .scope("openid","profile","email")
                .issuerUri("https://accounts.google.com")
                .build();
        return new InMemoryClientRegistrationRepository(registration);
    }

    @Bean
    @Order(1)
    public SecurityFilterChain googleOAuthChain(HttpSecurity http,GoogleIdentityService identities,ClientRegistrationRepository registration,
            @Value("${equiprent.auth.google.callback:http://localhost:8080/oauth2/demo}") String callback) throws Exception {
        URI destination=URI.create(callback);
        if(destination.getHost()==null || destination.getUserInfo()!=null || destination.getFragment()!=null
                ||destination.getQuery()!=null
                ||!("https".equals(destination.getScheme()) || ("http".equals(destination.getScheme())
                &&Set.of("localhost","127.0.0.1","::1").contains(destination.getHost()))))
            throw new IllegalStateException("Google callback must be a fixed HTTPS URL or localhost HTTP URL.");
        var resolver=new DefaultOAuth2AuthorizationRequestResolver(registration,"/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
        var paths=PathPatternRequestMatcher.withDefaults();
        http.securityMatcher(new OrRequestMatcher(paths.matcher("/oauth2/**"),paths.matcher("/login/oauth2/**")))
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .formLogin(AbstractHttpConfigurer::disable).httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth->auth.anyRequest().permitAll())
                .oauth2Login(oauth->oauth
                        .authorizationEndpoint(endpoint->endpoint.authorizationRequestResolver(resolver))
                        .authorizedClientRepository(new HttpSessionOAuth2AuthorizedClientRepository())
                        .successHandler((request,response,authentication)->success(identities,destination,request,response,authentication))
                        .failureHandler((request,response,exception)->finish(request,response,destination,"error=google_sign_in_failed")));
        return http.build();
    }
    private static void success(GoogleIdentityService identities,URI destination,HttpServletRequest req,
                                HttpServletResponse res,Authentication authentication) throws IOException {
        String fragment;
        try {
            if(!(authentication.getPrincipal() instanceof OidcUser user)) throw new IllegalStateException();
            var token=user.getIdToken();
            String code=identities.complete(token.getSubject(),token.getEmail(),
                    Boolean.TRUE.equals(token.getEmailVerified()),token.getFullName());
            fragment="code="+code;
        } catch (RuntimeException ex) {
            fragment="error=google_sign_in_failed";
        }
        finish(req,res,destination,fragment);
    }
    private static void finish(HttpServletRequest req,HttpServletResponse res,URI destination,String fragment) throws IOException {
        var session=req.getSession(false);
        if(session!=null) session.invalidate();
        SecurityContextHolder.clearContext();
        res.setHeader("Cache-Control","no-store");
        res.setHeader("Referrer-Policy","no-referrer");
        res.sendRedirect(destination.toASCIIString()+"#"+fragment);
    }
}
