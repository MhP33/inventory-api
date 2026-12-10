package com.example.inventory.service;

import com.example.inventory.dto.*;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Product;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.exception.ProductNotFoundException;
import com.example.inventory.exception.RepeatedCategoryNameException;
import com.example.inventory.exception.RepeatedProductNameException;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper Mapper;

    public ProductService(ProductRepository productRepository, ProductMapper mapper) {
        this.productRepository = productRepository;
        Mapper = mapper;
    }

    public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {

        if (productRepository.existsByNameIgnoreCase(productCreateRequest.name())) {
            throw new RepeatedProductNameException(productCreateRequest.name());
        }
        Product product = productRepository.save(Mapper.toEntity(productCreateRequest));
        return Mapper.toResponse(product);
    }

    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        return Mapper.toResponse(product);

    }

    public Page<ProductResponse> findAll(Pageable pageable) {
        Page<Product> ProductPage = productRepository.findAll(pageable);
        return ProductPage.map(product -> Mapper.toResponse(product));
    }

    public ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        boolean nameNotOk = productRepository.existsByNameIgnoreCaseAndIdNot(productUpdateRequest.name(), id);
        if (nameNotOk) {
            throw new RepeatedCategoryNameException(productUpdateRequest.name());
        }
        product.setName(productUpdateRequest.name());
        product.setPrice(productUpdateRequest.price());
        product.setCategoryId(productUpdateRequest.categoryId());
        Product editedProduct = productRepository.save(product);
        return Mapper.toResponse(editedProduct);
    }

    public void deleteProduct(Long id){
        Product product = productRepository.findById(id).orElseThrow(() ->  new ProductNotFoundException(id));
        productRepository.delete(product);
    }
}
