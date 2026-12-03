package com.java.spring_boot_practice.services.impl;

import com.java.spring_boot_practice.DTOs.requests.OrderItemRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.OrderMapper;
import com.java.spring_boot_practice.models.Customer;
import com.java.spring_boot_practice.models.Eorder;
import com.java.spring_boot_practice.models.OrderDetail;
import com.java.spring_boot_practice.models.Product;
import com.java.spring_boot_practice.repositories.CustomerRepo;
import com.java.spring_boot_practice.repositories.OrderRepo;
import com.java.spring_boot_practice.repositories.ProductRepo;
import com.java.spring_boot_practice.repositories.StaffRepo;
import com.java.spring_boot_practice.services.OrderServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class OrderServiceImpl implements OrderServices {
    private final OrderRepo orderRepo;
    private final CustomerRepo customerRepo;
    private final StaffRepo staffRepo;
    private final ProductRepo productRepo;
    private final OrderMapper orderMapper;

    @Override
    public OrderResponseDTO getOrderById(Long id) {
        return orderMapper.toOrderResponseDTO(
                orderRepo.findByIdWithDetails(id).orElseThrow(() -> new RuntimeException("Khong tim thay order")));
    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO) {
        // TODO Auto-generated method stub
        Customer customer = customerRepo.findByCustomerId(orderRequestDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay khach hang"));
        Eorder order = new Eorder();
        order.setOrderCode("OD" + System.currentTimeMillis());
        order.setCustomer(customer);
        order.setAddressOrder(customer.getCustomerAddress());
        order.setOrderDate(LocalDate.now());

        Map<Long, Integer> mergedItems = new TreeMap<>();
        for (OrderItemRequestDTO item : orderRequestDTO.getItems()) {
            mergedItems.merge(item.getProductId(), item.getQuantity(), Integer::sum);

        }
        for (Map.Entry<Long, Integer> entry : mergedItems.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productRepo.findByProductIdWithLock(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay san pham"));

            if (product.getStock() < quantity) {
                throw new GeneralException("San pham" + product.getProdName() + "khong du");
            }
            product.setStock(product.getStock() - quantity);

            OrderDetail detail = OrderDetail.builder().product(product).quantity(quantity).unitPrice(product.getPrice())
                    .build();
            order.addOrderDetail(detail);
        }
        order.setStaff(staffRepo.findByStaffCode(orderRequestDTO.getStaffCode())
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien")));
        Eorder savedOrder = orderRepo.save(order);
        return orderMapper.toOrderResponseDTO(savedOrder);
    }

    @Override
    public List<OrderResponseDTO> getAllOrders() {
        // TODO Auto-generated method stub
        return orderRepo.findAll().stream().map(orderMapper::toOrderResponseDTO).toList();
    }
}
