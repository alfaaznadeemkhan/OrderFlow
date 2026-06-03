package com.orderflow.kafka;

import com.orderflow.dto.OrderEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrderEvent(OrderEvent event) {

        kafkaTemplate.send("order-topic", event);

        System.out.println("Order Event Produced: " + event.getProductName());
    }
}