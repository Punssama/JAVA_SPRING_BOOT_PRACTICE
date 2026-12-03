package com.java.spring_boot_practice.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class PurchaseDetailId {

    @Column(name = "purchase_receipt_id")
    private Long purchaseReceiptId;
    @Column(name = "prod_id")
    private Long prodId;
}
