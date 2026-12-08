package com.java.spring_boot_practice.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.java.spring_boot_practice.DTOs.requests.OrderItemRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.OrderMapper;
import com.java.spring_boot_practice.models.Customer;
import com.java.spring_boot_practice.models.Eorder;
import com.java.spring_boot_practice.models.Product;
import com.java.spring_boot_practice.models.Staff;
import com.java.spring_boot_practice.repositories.CustomerRepo;
import com.java.spring_boot_practice.repositories.OrderRepo;
import com.java.spring_boot_practice.repositories.ProductRepo;
import com.java.spring_boot_practice.repositories.StaffRepo;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepo orderRepo;
    @Mock
    private CustomerRepo customerRepo;
    @Mock
    private StaffRepo staffRepo;
    @Mock
    private ProductRepo productRepo;
    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer activeCustomer;
    private Staff activeStaff;
    private Product laptop;

    @BeforeEach
    void setUp() {
        activeCustomer = new Customer();
        activeCustomer.setCustomerId(1L);
        activeCustomer.setCustomerCode("C01");
        activeCustomer.setCustomerName("Nguyen Van A");
        activeCustomer.setCustomerAddress("Ha Noi");
        activeCustomer.setIsActive(true);

        activeStaff = new Staff();
        activeStaff.setStaffId(10L);
        activeStaff.setStaffCode("S01");
        activeStaff.setStaffName("Tran Thi B");
        activeStaff.setIsActive(true);

        laptop = new Product();
        laptop.setProdId(100L);
        laptop.setProdCode("P01");
        laptop.setProdName("Macbook Air M2");
        laptop.setStock(10);
        laptop.setPrice(BigDecimal.valueOf(24_500_000));
        laptop.setIsActive(true);
    }

    @Test
    void placeOrder_Success_MergesDuplicateItemsAndDeductsStock() {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO();
        item1.setProductId(100L);
        item1.setQuantity(2);

        OrderItemRequestDTO item2 = new OrderItemRequestDTO();
        item2.setProductId(100L);
        item2.setQuantity(3);

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        request.setStaffCode("S01");
        request.setItems(List.of(item1, item2));

        OrderResponseDTO expectedResponse = new OrderResponseDTO();
        expectedResponse.setCustomerName("Nguyen Van A");
        expectedResponse.setStaffName("Tran Thi B");

        when(customerRepo.findByCustomerId(1L)).thenReturn(Optional.of(activeCustomer));
        when(staffRepo.findByStaffCode("S01")).thenReturn(Optional.of(activeStaff));
        when(productRepo.findByProductIdWithLock(100L)).thenReturn(Optional.of(laptop));
        when(orderRepo.save(any(Eorder.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toOrderResponseDTO(any(Eorder.class))).thenReturn(expectedResponse);

        OrderResponseDTO actual = orderService.placeOrder(request);

        assertThat(actual.getCustomerName()).isEqualTo("Nguyen Van A");
        assertThat(laptop.getStock()).isEqualTo(5);

        ArgumentCaptor<Eorder> orderCaptor = ArgumentCaptor.forClass(Eorder.class);
        verify(orderRepo, times(1)).save(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getOrderDetails()).hasSize(1);
        assertThat(orderCaptor.getValue().getOrderDetails().get(0).getQuantity()).isEqualTo(5);
    }

    @Test
    void placeOrder_ThrowsGeneralException_WhenStockIsInsufficient() {
        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductId(100L);
        item.setQuantity(15);

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        request.setStaffCode("S01");
        request.setItems(List.of(item));

        when(customerRepo.findByCustomerId(1L)).thenReturn(Optional.of(activeCustomer));
        when(staffRepo.findByStaffCode("S01")).thenReturn(Optional.of(activeStaff));
        when(productRepo.findByProductIdWithLock(100L)).thenReturn(Optional.of(laptop));

        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(GeneralException.class)
                .hasMessageContaining("Macbook Air M2");

        assertThat(laptop.getStock()).isEqualTo(10);
        verify(orderRepo, never()).save(any());
    }

    @Test
    void placeOrder_ThrowsResourceNotFound_WhenCustomerNotFound() {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(999L);

        when(customerRepo.findByCustomerId(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productRepo, never()).findByProductIdWithLock(any());
        verify(orderRepo, never()).save(any());
    }

    @Test
    void placeOrder_ThrowsResourceNotFound_WhenStaffNotFound() {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        request.setStaffCode("INVALID");

        when(customerRepo.findByCustomerId(1L)).thenReturn(Optional.of(activeCustomer));
        when(staffRepo.findByStaffCode("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(orderRepo, never()).save(any());
    }

    @Test
    void getOrderById_ThrowsResourceNotFound_WhenOrderDoesNotExist() {
        when(orderRepo.findByIdWithDetails(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}