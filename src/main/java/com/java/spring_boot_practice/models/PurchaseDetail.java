package com.java.spring_boot_practice.models;

import java.math.BigDecimal;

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
@Entity
@Setter
@Getter
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "purchase_detail")
public class PurchaseDetail {
    @EmbeddedId
    @EqualsAndHashCode.Include
    @Builder.Default
    private PurchaseDetailId id = new PurchaseDetailId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("purchaseReceiptId")
    @JoinColumn(name = "purchase_receipt_id")
    private PurchaseReceipt purchaseReceipt;

    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "prod_id")
    @MapsId("prodId")
    private Product product;
    private int quantity;
    private BigDecimal price;

}
