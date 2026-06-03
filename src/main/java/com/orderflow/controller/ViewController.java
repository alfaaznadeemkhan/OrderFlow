package com.orderflow.controller;

import com.orderflow.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final ProductService productService;

    @GetMapping("/")
    public String loginPage() {

        return "login";
    }

    @GetMapping("/admin")
    public String admin() {

        return "admin";
    }

    @GetMapping("/products")
    public String products(Model model) {

        model.addAttribute("products", productService.getAllProducts());

        return "products";
    }

    @GetMapping("/cart")
    public String cart() {

        return "cart";
    }
}