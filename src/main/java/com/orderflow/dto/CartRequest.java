package com.orderflow.dto;

import lombok.Data;

@Data
public class CartRequest {

    private String userEmail;

    private String productName;

    private Integer quantity;
}