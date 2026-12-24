package com.java.spring_boot_practice.Enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Permission {
    // Order
    ORDER_READ("order:read"), ORDER_CREATE("order:create"), ORDER_DELETE("order:delete"), ORDER_UPDATE("order:update"),
    ORDER_EXPORT("order:export"),

    // Staff
    STAFF_READ("staff:read"), STAFF_CREATE("staff:create"), STAFF_UPDATE("staff:update"), STAFF_DELETE("staff:delete"),

    // User
    USER_READ("user:read"), USER_CREATE("user:create"), USER_UPDATE("user:update"), USER_DELETE("user:delete"),

    // Product
    PRODUCT_READ("product:read"), PRODUCT_CREATE("product:create"), PRODUCT_UPDATE("product:update"),
    PRODUCT_DELETE("product:delete"),

    // Customer
    CUSTOMER_READ("customer:read"), CUSTOMER_CREATE("customer:create"), CUSTOMER_UPDATE("customer:update"),
    CUSTOMER_DELETE("customer:delete"),

    // FILE
    FILE_READ("file:read"), FILE_UPDATE("file:update"), FILE_DELELTE("file:delete"), FILE_VIEW("file:view"),
    FILE_DOWNLOAD("file:download"), FILE_UPLOAD("file:upload"), FILE_SUBMIT("file:submit");

    private final String value;
}