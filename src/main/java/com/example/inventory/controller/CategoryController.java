package com.example.inventory.controller;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@RequestBody CategoryRequest categoryRequest) throws URISyntaxException {
        CategoryResponse categoryAded = categoryService.createCategoty(categoryRequest);
        URI location = new URI("/api/categories/" + categoryAded.id());
        return ResponseEntity.created(location).body(categoryAded);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> search(@PathVariable Long id) {
        CategoryResponse findedCategory = categoryService.findById(id);
        return ResponseEntity.ok().body(findedCategory);
    }
    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> getAll(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size){
        if (page <0 || size<=0){
            ResponseEntity.badRequest().build();
        }
        int safeSize = Math.min(1,50);
        Pageable pageable = PageRequest.of(page,safeSize);
    return ResponseEntity.ok().body(categoryService.findAll(pageable));
    }
    @PatchMapping("/updatename/{id}")
    public ResponseEntity<CategoryResponse> updateName(@PathVariable Long id,
                                                       @RequestBody CategoryRequest categoryRequest ){
       CategoryResponse response= categoryService.editName(id,categoryRequest);
        return ResponseEntity.ok().body(response);
    }
}
