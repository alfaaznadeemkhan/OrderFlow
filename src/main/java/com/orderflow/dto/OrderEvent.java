package com.orderflow.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEvent implements Serializable {

    private Long orderId;

    private String productName;

    private Integer quantity;

    private String userEmail;
}