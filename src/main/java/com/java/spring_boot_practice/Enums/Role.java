package com.java.spring_boot_practice.Enums;

import static com.java.spring_boot_practice.Enums.Permission.*;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    CUSTOMER(Set.of(ORDER_CREATE, ORDER_READ)),

    STAFF(Set.of(ORDER_CREATE, STAFF_READ)),

    MANAGER(Set.of(STAFF_CREATE, STAFF_DELETE, STAFF_UPDATE, STAFF_READ, ORDER_CREATE, ORDER_READ)),

    ADMIN(Set.of(USER_CREATE, USER_UPDATE, USER_READ, USER_DELETE));

    private final Set<Permission> permissions;

    public Collection<GrantedAuthority> getGrantedAuthorities() {
        List<GrantedAuthority> authorities = this.permissions.stream()
                .map(p -> (GrantedAuthority) new SimpleGrantedAuthority(p.getValue())).collect(Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }

}
