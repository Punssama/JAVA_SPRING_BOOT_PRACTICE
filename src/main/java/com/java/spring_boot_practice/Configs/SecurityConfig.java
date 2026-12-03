package com.java.spring_boot_practice.Configs;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.java.spring_boot_practice.Enums.Role;

import lombok.RequiredArgsConstructor;

@EnableMethodSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtDecoderConfiguration jwtDecoderConfiguration;
    private final JwtACConfiguration jwtACConfiguration;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable) // Tắt CSRF để test
                // POST/PUT/DELETE trên Swagger/Postman
                .authorizeHttpRequests(auth -> auth.requestMatchers("/api/v1/auth/**", "/swagger-ui/**").permitAll()
                        .anyRequest().authenticated() // Tạm
                // cho
                // phép
                // toàn bộ request đi qua
                // trong lúc đang code CRUD

                ).oauth2ResourceServer(oauth2 -> oauth2.jwt(jwtConfigurer -> jwtConfigurer
                        .decoder(jwtDecoderConfiguration).jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter authoritiesConverter = new JwtAuthenticationConverter();
        authoritiesConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String roleName = jwt.getClaimAsString("role");
            if (roleName == null || roleName.isBlank()) {
                return List.of();
            }
            try {
                return Role.valueOf(roleName.toUpperCase()).getGrantedAuthorities();
            } catch (IllegalArgumentException e) {
                return List.of();
            }
        });
        return authoritiesConverter;

    }
}
