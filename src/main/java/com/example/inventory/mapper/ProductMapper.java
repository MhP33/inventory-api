package com.example.inventory.mapper;

import com.example.inventory.dto.ProductCreateRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.dto.ProductUpdateRequest;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Product;
import com.example.inventory.repository.CategoryRepository;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {


    public Product toEntity(ProductCreateRequest productCreateRequest) {
        Product product = new Product();
        product.setName(productCreateRequest.name());
        product.setPrice(productCreateRequest.price());
        product.setQuantity(productCreateRequest.quantity());
        product.setCategoryId(productCreateRequest.categoryId());
        return product;

    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getQuantity(), product.getCategoryId().getId(), product.getCategoryId().getName());
    }

    public Product toEntityUpdate(ProductUpdateRequest productUpdateRequest) {
        Product product = new Product();
        product.setName(productUpdateRequest.name());
        product.setPrice(productUpdateRequest.price());
        product.setCategoryId(productUpdateRequest.categoryId());
        return product;
    }
}
