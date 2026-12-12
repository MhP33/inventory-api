package com.example.inventory.service;

import com.example.inventory.dto.*;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Product;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.exception.ProductNotFoundException;
import com.example.inventory.exception.RepeatedProductNameException;
import com.example.inventory.exception.WrongPatameterExpception;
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
import java.util.Map;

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

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        Page<Product> productPage = productRepository.findAll(pageable);
        return productPage.map(product -> productMapper.toResponse(product));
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

    @Transactional
    public Page<ProductResponse> search(String name, Long categoryId, String direction, String sortBy, int size, int page) {
        List<String> sort_By_fields = List.of("name", "price", "id", "quantity");
        List<String> direction_fields = List.of("desc", "asc");
        boolean sortByOk = sort_By_fields.contains(sortBy.toLowerCase());
        boolean directionOk = direction_fields.contains(direction.toLowerCase());

        if (!sortByOk || !directionOk) {
            throw new WrongPatameterExpception();
        }
        int safeSize = Math.min(size, 50);

        Sort sort = Sort.by(sortBy.toLowerCase()).descending().and(Sort.by("name").descending());
        Sort sortAsc = Sort.by(sortBy.toLowerCase()).ascending().and(Sort.by("name").descending());
        Pageable pageable = PageRequest.of(page, safeSize, sort);
        if (direction.trim().equalsIgnoreCase("asc")) {
            pageable = PageRequest.of(page, safeSize, sortAsc);
        }
        Page<Product> productPage ;
       if (name == null && categoryId != null) {
            productPage = productRepository.findByCategoryId(categoryId, pageable);
        } else if (name != null && categoryId == null) {
            productPage = productRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        } else if (name != null && categoryId != null) {
            productPage = productRepository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, name.trim(), pageable);
        }else { productPage = productRepository.findAll(pageable);}
        return productPage.map(product -> productMapper.toResponse(product));

    }
}
