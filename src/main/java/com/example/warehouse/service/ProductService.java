package com.example.warehouse.service;

import com.example.warehouse.dto.ProductRequest;
import com.example.warehouse.dto.ProductResponse;
import com.example.warehouse.exception.BusinessRuleException;
import com.example.warehouse.exception.ResourceNotFoundException;
import com.example.warehouse.model.Product;
import com.example.warehouse.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final MapperService mapperService;

    public ProductService(ProductRepository productRepository, MapperService mapperService) {
        this.productRepository = productRepository;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(mapperService::toProductResponse).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        productRepository.findBySku(request.sku()).ifPresent(product -> {
            throw new BusinessRuleException("Product SKU already exists: " + request.sku());
        });
        Product product = new Product();
        product.setName(request.name());
        product.setSku(request.sku());
        product.setTotalStock(request.totalStock());
        return mapperService.toProductResponse(productRepository.save(product));
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }
}
