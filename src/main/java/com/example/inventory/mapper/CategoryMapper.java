package com.example.inventory.mapper;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category toEntity(CategoryRequest categoryRequest) {
        Category category = new Category();
        category.setName(categoryRequest.name());
        return category;
    }

    public CategoryResponse toResponse(Category category){
        return new CategoryResponse(category.getName(), category.getId(), category.isActive());
    }
}
