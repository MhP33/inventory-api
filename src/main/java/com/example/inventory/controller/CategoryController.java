package com.example.inventory.controller;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> postCategory(@Valid @RequestBody CategoryRequest categoryRequest) {
        CategoryResponse categoryAded = categoryService.createCategory(categoryRequest);
        return ResponseEntity.created(URI.create("/api/categories/" + categoryAded.id())).body(categoryAded);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(@PathVariable Long id) {
        CategoryResponse findedCategory = categoryService.findById(id);
        return ResponseEntity.ok().body(findedCategory);
    }
    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> getAll(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size){
        if (page <0 || size<=0){
          return ResponseEntity.badRequest().build();
        }
        int safeSize = Math.min(size,50);
        Pageable pageable = PageRequest.of(page,safeSize);
        Page<CategoryResponse> categoryList = categoryService.findAll(pageable);

    return ResponseEntity.ok().body(categoryList);
    }
    @PatchMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateName(@PathVariable Long id,
                                                      @Valid @RequestBody CategoryRequest categoryRequest ){
       CategoryResponse response= categoryService.editName(id,categoryRequest);
        return ResponseEntity.ok().body(response);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id){
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
