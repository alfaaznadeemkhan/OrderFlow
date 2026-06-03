package com.orderflow.service;

import com.orderflow.dto.OrderEvent;
import com.orderflow.dto.OrderRequest;
import com.orderflow.entity.Order;
import com.orderflow.entity.Product;
import com.orderflow.enums.OrderStatus;
import com.orderflow.kafka.OrderProducer;
import com.orderflow.repository.OrderRepository;
import com.orderflow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderProducer orderProducer;

    public String placeOrder(OrderRequest request) {

        Product product = productRepository.findAll()
                .stream()
                .filter(p -> p.getName()
                        .equalsIgnoreCase(request.getProductName()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        Order order = Order.builder()
                .userEmail(request.getUserEmail())
                .productName(product.getName())
                .quantity(request.getQuantity())
                .status(OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);

        OrderEvent event = OrderEvent.builder()
                .orderId(savedOrder.getId())
                .productName(product.getName())
                .quantity(request.getQuantity())
                .userEmail(request.getUserEmail())
                .build();

        orderProducer.sendOrderEvent(event);

        return "Order Placed Successfully";
    }
}