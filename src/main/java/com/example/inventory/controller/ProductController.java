package com.example.inventory.controller;

import com.example.inventory.dto.*;
import com.example.inventory.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }


    @PostMapping
    public ResponseEntity<ProductResponse> postProduct(@Valid @RequestBody ProductCreateRequest productCreateRequest) {
        ProductResponse productAded = productService.createProduct(productCreateRequest);
        return ResponseEntity.created(URI.create("/api/products/" + productAded.id())).body(productAded);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        ProductResponse findedProduct = productService.findById(id);
        return ResponseEntity.ok().body(findedProduct);
    }
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAll(@RequestParam(required = false) String direction,
                                                        @RequestParam (required = false) String sortBy,
                                                        @RequestParam(required = false) Long categoryId,
                                                        @RequestParam (required = false) String name,
                                                        @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size){
        if (page <0 || size<=0){
            return ResponseEntity.badRequest().build();
        }
        int safeSize = Math.min(size,50);
        Pageable pageable = PageRequest.of(page,safeSize);
        Page<ProductResponse> productList = productService.findAll(pageable);
        return ResponseEntity.ok().body(productList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                       @Valid @RequestBody ProductUpdateRequest productUpdateRequest ){
        ProductResponse response = productService.updateProduct(id,productUpdateRequest);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
