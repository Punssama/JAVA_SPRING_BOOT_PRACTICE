package com.java.spring_boot_practice.services.impl;

import com.java.spring_boot_practice.services.FileServices.FileService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.OrderItemRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileDownloadResult;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.OrderMapper;
import com.java.spring_boot_practice.models.Customer;
import com.java.spring_boot_practice.models.Eorder;
import com.java.spring_boot_practice.models.OrderDetail;
import com.java.spring_boot_practice.models.Product;
import com.java.spring_boot_practice.models.Staff;
import com.java.spring_boot_practice.repositories.CustomerRepo;
import com.java.spring_boot_practice.repositories.OrderRepo;
import com.java.spring_boot_practice.repositories.ProductRepo;
import com.java.spring_boot_practice.repositories.StaffRepo;
import com.java.spring_boot_practice.services.OrderServices;
import com.java.spring_boot_practice.services.FileServices.HtmlToPdfConverter;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderServices {
    private final FileService fileService;
    private final OrderRepo orderRepo;
    private final CustomerRepo customerRepo;
    private final StaffRepo staffRepo;
    private final ProductRepo productRepo;
    private final OrderMapper orderMapper;
    private final TemplateEngine templateEngine;

    @Override
    public OrderResponseDTO getOrderById(Long id) {
        return orderMapper.toOrderResponseDTO(orderRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay order: " + id)));
    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO) {
        Customer customer = customerRepo.findByCustomerId(orderRequestDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay khach hang"));
        if (!Boolean.TRUE.equals(customer.getIsActive())) {
            throw new GeneralException("Khach hang da ngung hoat dong");
        }

        Staff staff = null;
        if (orderRequestDTO.getStaffCode() != null && !orderRequestDTO.getStaffCode().isBlank()) {
            staff = staffRepo.findByStaffCode(orderRequestDTO.getStaffCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien"));
            if (!Boolean.TRUE.equals(staff.getIsActive())) {
                throw new GeneralException("Nhan vien da ngung hoat dong");
            }
        }

        Eorder order = new Eorder();
        order.setOrderCode("OD" + UUID.randomUUID());
        order.setCustomer(customer);
        order.setStaff(staff);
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
                    .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay san pham: " + productId));

            if (!Boolean.TRUE.equals(product.getIsActive())) {
                throw new GeneralException("San pham " + product.getProdName() + " da ngung kinh doanh");
            }
            if (product.getStock() < quantity) {
                throw new GeneralException("San pham " + product.getProdName() + " khong du");
            }
            product.setStock(product.getStock() - quantity);

            OrderDetail detail = OrderDetail.builder().product(product).quantity(quantity).unitPrice(product.getPrice())
                    .build();
            order.addOrderDetail(detail);
        }

        Eorder savedOrder = orderRepo.save(order);
        return orderMapper.toOrderResponseDTO(savedOrder);
    }

    @Override
    public FileDownloadResult exportInvoice(String orderCode, Authentication authentication) {
        Eorder eorder = orderRepo.findByOrderCodeWithDetails(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Cant find your order"));
        OrderResponseDTO htmlDto = orderMapper.toOrderResponseDTO(eorder);
        Context context = new Context();
        context.setVariable("order", htmlDto);
        String html = templateEngine.process("invoice", context);
        return fileService.getHtmlAsPdf(html, orderCode + ".pdf");
    }

    // public record FileDownloadResult(Resource resource, String originalFilename,
    // String contentType, Long size) {

    @Override
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepo.findAll().stream().map(orderMapper::toOrderResponseDTO).toList();
    }
    // QUAN TRI FILE (CRUD FILE)
    // view file (anh, pdf)
    // down file

    // convert tat ca cac loai file sang pdf
    // doc libre office
    // vi du 1 don hang xuat ra pdf bang noi dung nhieu don hang
    // on lai cac status code
    // cai thien them login limit
    // them tu dong logout khi het thoi gian refreshtoken
}