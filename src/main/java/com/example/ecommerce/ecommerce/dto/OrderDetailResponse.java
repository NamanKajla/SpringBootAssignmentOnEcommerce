package com.example.ecommerce.ecommerce.dto;

import com.example.ecommerce.ecommerce.model.OrderItem;
import com.example.ecommerce.ecommerce.model.Payment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
    private String id;
    private String userId;
    private Double totalAmount;
    private String status;
    private Payment payment;
    private List<OrderItem> items;
}
