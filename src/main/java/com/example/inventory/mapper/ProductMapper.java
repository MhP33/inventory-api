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
        return product;

    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getQuantity(), product.getCategory().getId(), product.getCategory().getName());
    }

    public void entityUpdate(Product product,ProductUpdateRequest productUpdateRequest) {
        product.setName(productUpdateRequest.name());
        product.setPrice(productUpdateRequest.price());
    }
}
