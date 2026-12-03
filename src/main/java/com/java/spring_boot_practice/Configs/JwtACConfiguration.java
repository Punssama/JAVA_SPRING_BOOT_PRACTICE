package com.java.spring_boot_practice.Configs;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Component;

import com.java.spring_boot_practice.Enums.Role;

@Component
public class JwtACConfiguration {
    // @Bean
    // public JwtAuthenticationConverter jwtAuthenticationConverter() {
    // JwtAuthenticationConverter authoritiesConverter = new
    // JwtAuthenticationConverter();
    // authoritiesConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
    // String roleName = jwt.getClaimAsString("role");
    // if (roleName == null || roleName.isBlank()) {
    // return List.of();
    // }
    // try {
    // return Role.valueOf(roleName.toUpperCase()).getGrantedAuthorities();
    // } catch (IllegalArgumentException e) {
    // return List.of();
    // }
    // });
    // return authoritiesConverter;

    // }
}
