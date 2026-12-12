package com.example.inventory.service;

import com.example.inventory.dto.*;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Product;
import com.example.inventory.exception.*;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.repository.CategoryRepository;
import com.example.inventory.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;

        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {
        if (productRepository.existsByNameIgnoreCase(productCreateRequest.name())) {
            throw new RepeatedProductNameException(productCreateRequest.name());
        }
        Product product = productMapper.toEntity(productCreateRequest);
        Category category = categoryRepository.findById(productCreateRequest.categoryId()).orElseThrow(() -> new CategoryNotFoundException(productCreateRequest.categoryId()));
        product.setCategory(category);
        Product newProduct = productRepository.save(product);
        return productMapper.toResponse(newProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        return productMapper.toResponse(product);

    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        boolean nameNotOk = productRepository.existsByNameIgnoreCaseAndIdNot(productUpdateRequest.name(), id);
        if (nameNotOk) {
            throw new RepeatedProductNameException(productUpdateRequest.name());
        }
        Category category = categoryRepository.findById(productUpdateRequest.categoryId()).orElseThrow(() -> new CategoryNotFoundException(productUpdateRequest.categoryId()));
        productMapper.entityUpdate(product, productUpdateRequest);
        product.setCategory(category);
        Product editedProduct = productRepository.save(product);
        return productMapper.toResponse(editedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String name, Long categoryId, String direction, String sortBy, int page, int size) {
        List<String> sort_By_fields = List.of("name", "price", "id", "quantity");
        List<String> direction_fields = List.of("desc", "asc");
        boolean sortByOk = sort_By_fields.contains(sortBy.toLowerCase().trim());
        boolean directionOk = direction_fields.contains(direction.toLowerCase().trim());
        if (name != null && name.isBlank()) {
            name = null;
        }
        if (page < 0 || size <= 0) {
            throw new WrongParameterException("invalid page and size input shouldn't be negative and be size must be more than 1");}
            if (!sortByOk || !directionOk) {
                throw new WrongParameterException("invalid sorting input sortBy should be name,price,id or quantity and direction is desc or asc");
            }
            int safeSize = Math.min(size, 50);
            Sort.Direction sortDirection = Sort.Direction.fromString(direction.trim().toLowerCase());
            String cleansortBy = sortBy.trim().toLowerCase();
            Sort sort = Sort.by(sortDirection, cleansortBy);
            if (!cleansortBy.equals("id")) {
                sort = Sort.by(sortDirection, cleansortBy).and(Sort.by("id").descending());
            }
            Pageable pageable = PageRequest.of(page, safeSize, sort);

            Page<Product> productPage;
            if (name == null && categoryId != null) {
                productPage = productRepository.findByCategoryId(categoryId, pageable);
            } else if (name != null && categoryId == null) {
                productPage = productRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
            } else if (name != null && categoryId != null) {
                productPage = productRepository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, name.trim(), pageable);
            } else {
                productPage = productRepository.findAll(pageable);
            }
            return productPage.map(product -> productMapper.toResponse(product));

        }
    }

