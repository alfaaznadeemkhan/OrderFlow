package com.orderflow.controller;

import com.orderflow.dto.CartRequest;
import com.orderflow.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public String addToCart(
            @RequestBody CartRequest request
    ) {

        return cartService.addToCart(request);
    }

    @GetMapping("/{email}")
    public Map<Object, Object> getCart(
            @PathVariable String email
    ) {

        return cartService.getCart(email);
    }

    @DeleteMapping("/remove")
    public String removeFromCart(
            @RequestParam String email,
            @RequestParam String productName
    ) {

        return cartService.removeFromCart(
                email,
                productName
        );
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String email) {

        return cartService.checkoutCart(email);
    }
}