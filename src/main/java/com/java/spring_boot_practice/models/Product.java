package com.java.spring_boot_practice.models;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Entity
@Setter
@Getter
@Table(name = "product")

public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prodId;
    private String prodCode;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prod_type_id")
    private ProductType productType;
    private String prodName;
    private int stock;
    private BigDecimal price;
    private Boolean isActive = true;

}
