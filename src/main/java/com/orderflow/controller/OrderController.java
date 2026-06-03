package com.orderflow.controller;

import com.orderflow.dto.OrderRequest;
import com.orderflow.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public String placeOrder(@RequestBody OrderRequest request) {

        return orderService.placeOrder(request);
    }
}