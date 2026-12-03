package com.java.spring_boot_practice.mappers;

import java.math.BigDecimal;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import com.java.spring_boot_practice.DTOs.responses.OrderItemsResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.models.Eorder;
import com.java.spring_boot_practice.models.OrderDetail;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    @Mapping(source = "customer.customerName", target = "customerName")
    @Mapping(source = "orderDetails", target = "items")
    @Mapping(target = "totalPriceOfOrder", expression = "java(caculateTotal(eorder))")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "staff.staffName", target = "staffName")
    OrderResponseDTO toOrderResponseDTO(Eorder eorder);

    @Mapping(source = "product.prodName", target = "prodName")
    @Mapping(target = "total", expression = "java(detail.getUnitPrice().multiply(java.math.BigDecimal.valueOf(detail.getQuantity())))")
    OrderItemsResponseDTO toOrderItemsResponseDTO(OrderDetail detail);

    default BigDecimal caculateTotal(Eorder eorder) {
        if (eorder.getOrderDetails() == null) {
            return BigDecimal.ZERO;
        }
        return eorder.getOrderDetails().stream()
                .map(d -> d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
