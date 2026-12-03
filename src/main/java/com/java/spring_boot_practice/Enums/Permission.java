package com.java.spring_boot_practice.Enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@AllArgsConstructor
public enum Permission {
    // Order
    ORDER_READ("order:read"), ORDER_CREATE("order:create"),

    // Staff
    STAFF_READ("staff:read"), STAFF_CREATE("staff:create"), STAFF_UPDATE("staff:update"), STAFF_DELETE("staff:delete"),
    // User
    USER_READ("user:read"), USER_CREATE("user:create"), USER_UPDATE("user:update"), USER_DELETE("user:delete");

    private final String value;
}
