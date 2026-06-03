package com.orderflow.service;

import com.orderflow.dto.CartRequest;
import com.orderflow.dto.OrderEvent;
import com.orderflow.entity.Order;
import com.orderflow.entity.Product;
import com.orderflow.enums.OrderStatus;
import com.orderflow.kafka.OrderProducer;
import com.orderflow.repository.OrderRepository;
import com.orderflow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;

    private final ProductRepository productRepository;

    private final OrderRepository orderRepository;

    private final OrderProducer orderProducer;

    public String addToCart(CartRequest request) {

        String cartKey = "cart:" + request.getUserEmail();

        HashOperations<String, Object, Object> hashOps =
                redisTemplate.opsForHash();

        hashOps.put(
                cartKey,
                request.getProductName(),
                request.getQuantity()
        );

        return "Product Added To Cart";
    }

    public Map<Object, Object> getCart(String userEmail) {

        String cartKey = "cart:" + userEmail;

        return redisTemplate.opsForHash().entries(cartKey);
    }

    public String removeFromCart(
            String userEmail,
            String productName
    ) {

        String cartKey = "cart:" + userEmail;

        redisTemplate.opsForHash().delete(
                cartKey,
                productName
        );

        return "Product Removed From Cart";
    }

    public String checkoutCart(String userEmail) {

        String cartKey = "cart:" + userEmail;

        Map<Object, Object> cartItems =
                redisTemplate.opsForHash()
                        .entries(cartKey);

        if (cartItems.isEmpty()) {
            return "Cart is empty";
        }

        cartItems.forEach((key, value) -> {

            String productName = key.toString();

            Integer quantity =
                    Integer.parseInt(value.toString());

            Product product = productRepository.findAll()
                    .stream()
                    .filter(p -> p.getName()
                            .equalsIgnoreCase(productName))
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException("Product not found"));

            Order order = Order.builder()
                    .userEmail(userEmail)
                    .productName(productName)
                    .quantity(quantity)
                    .status(OrderStatus.PENDING)
                    .build();

            Order savedOrder =
                    orderRepository.save(order);

            OrderEvent event = OrderEvent.builder()
                    .orderId(savedOrder.getId())
                    .productName(productName)
                    .quantity(quantity)
                    .userEmail(userEmail)
                    .build();

            orderProducer.sendOrderEvent(event);
        });

        redisTemplate.delete(cartKey);

        return "Order Placed Successfully";
    }
}