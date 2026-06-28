package com.ecom.product.service;

import com.ecom.product.dto.ProductRequest;
import com.ecom.product.dto.ProductResponse;
import com.ecom.product.entity.Product;
import com.ecom.product.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepo productRepo;

    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromRequest(product, productRequest);
        return mapToProductResponse(productRepo.save(product));
    }

    public Optional<ProductResponse> updateProduct(Long id, ProductRequest productRequest) {
        return productRepo.findById(id).map(product -> {
            updateProductFromRequest(product, productRequest);
            return mapToProductResponse(productRepo.save(product));
        });
    }

    public List<Product> getAllProducts() {
        return productRepo.findByActive(true);
    }

    public boolean deleteProduct(Long id) {
        Optional<Product> product = productRepo.findById(id);
        if (product.isEmpty()) return false;
        product.get().setActive(false);
        productRepo.save(product.get());
        return true;
    }

    public List<ProductResponse> searchProduct(String keyword) {
        return productRepo.searchProducts(keyword).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    public Optional<ProductResponse> getProductById(Long id) {
        return productRepo.findById(id).map(this::mapToProductResponse);
    }

    private void updateProductFromRequest(Product product, ProductRequest req) {
        product.setName(req.getName());
        product.setCategory(req.getCategory());
        product.setPrice(req.getPrice());
        product.setDescription(req.getDescription());
        product.setStockQuantity(req.getStockQuantity());
        product.setImageUrl(req.getImageUrl());
    }

    private ProductResponse mapToProductResponse(Product p) {
        ProductResponse response = new ProductResponse();
        response.setId(p.getId());
        response.setName(p.getName());
        response.setCategory(p.getCategory());
        response.setPrice(p.getPrice());
        response.setDescription(p.getDescription());
        response.setStockQuantity(p.getStockQuantity());
        response.setActive(p.getActive());
        response.setImageUrl(p.getImageUrl());
        return response;
    }
}