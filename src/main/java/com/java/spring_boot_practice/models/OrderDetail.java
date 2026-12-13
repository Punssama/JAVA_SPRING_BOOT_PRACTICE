package com.java.spring_boot_practice.models;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "order_detail")
public class OrderDetail {
    @EmbeddedId
    @EqualsAndHashCode.Include
    @Builder.Default
    private OrderDetailId id = new OrderDetailId();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @MapsId("orderId")
    @JsonIgnore
    private Eorder eorder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prod_id", nullable = false)
    @MapsId("prodId")
    private Product product;
    private int quantity;

    @Column(nullable = false, precision = 18, scale = 2)
    @NonNull
    private BigDecimal unitPrice;
}
