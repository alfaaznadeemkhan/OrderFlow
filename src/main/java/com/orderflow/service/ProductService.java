package com.orderflow.service;

import com.orderflow.dto.ProductRequest;
import com.orderflow.entity.Product;
import com.orderflow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @CacheEvict(value = "products", allEntries = true)
    public Product createProduct(ProductRequest request) {

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .build();

        return productRepository.save(product);
    }

    @Cacheable(value = "products")
    public List<Product> getAllProducts() {

        System.out.println("Fetching products from DATABASE");

        return productRepository.findAll();
    }
}