package com.example.ecommerce.ecommerce.controller;

import com.example.ecommerce.ecommerce.dto.CreateOrderRequest;
import com.example.ecommerce.ecommerce.dto.OrderDetailResponse;
import com.example.ecommerce.ecommerce.dto.OrderResponse;
import com.example.ecommerce.ecommerce.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.createOrder(request);
        return ResponseEntity.ok(order);
    }
    
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrder(@PathVariable String orderId) {
        OrderDetailResponse order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }
}
