package com.orderflow.kafka;

import com.orderflow.dto.OrderEvent;
import com.orderflow.entity.Product;
import com.orderflow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderConsumer {

    private final ProductRepository productRepository;

    @CacheEvict(value = "products", allEntries = true)
    @KafkaListener(
            topics = "order-topic",
            groupId = "order-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(OrderEvent event) {

        Product product = productRepository.findAll()
                .stream()
                .filter(p -> p.getName()
                        .equalsIgnoreCase(event.getProductName()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        product.setStock(
                product.getStock() - event.getQuantity()
        );

        productRepository.save(product);

        System.out.println("========= ORDER EVENT CONSUMED =========");

        System.out.println("Product: " + event.getProductName());

        System.out.println("Remaining Stock: " + product.getStock());
    }
}