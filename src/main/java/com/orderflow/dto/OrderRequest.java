package com.orderflow.dto;

import lombok.Data;

@Data
public class OrderRequest {

    private String productName;

    private Integer quantity;

    private String userEmail;

}