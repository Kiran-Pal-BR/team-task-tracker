package com.example.tasktracker.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/projects/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/tasks/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/project-members/**").hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withJwkSetUri("http://localhost:8180/realms/tasktracker/protocol/openid-connect/certs").build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return converter;
    }

    private static class KeycloakRoleConverter implements Converter<Jwt, java.util.Collection<GrantedAuthority>> {
        private static final Logger log = LoggerFactory.getLogger(KeycloakRoleConverter.class);

        @Override
        public java.util.Collection<GrantedAuthority> convert(Jwt jwt) {
            log.info("JWT Subject: {}", jwt.getSubject());
            log.info("JWT Audience: {}", jwt.getAudience());
            log.info("JWT all claims: {}", jwt.getClaims());
            
            // Access nested claim: realm_access -> roles
            java.util.Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            java.util.List<String> roles = null;
            if (realmAccess != null) {
                roles = (java.util.List<String>) realmAccess.get("roles");
            }
            log.info("JWT realm_access.roles found: {}", roles);
            
            if (roles == null || roles.isEmpty()) {
                log.warn("No realm_access.roles found in JWT token!");
                return java.util.Collections.emptyList();
            }
            java.util.List<GrantedAuthority> authorities = new java.util.ArrayList<>();
            for (String role : roles) {
                String authority = "ROLE_" + role.toUpperCase();
                authorities.add(new SimpleGrantedAuthority(authority));
                log.info("Converted role '{}' to authority '{}'", role, authority);
            }
            return authorities;
        }
    }
}