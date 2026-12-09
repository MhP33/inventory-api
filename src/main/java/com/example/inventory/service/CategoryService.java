package com.example.inventory.service;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.entity.Category;
import com.example.inventory.mapper.CategoryMapper;
import com.example.inventory.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {
    final private CategoryRepository categoryRepository;
    final private CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public CategoryResponse createCategoty(CategoryRequest categoryRequest) {
        if (categoryRequest.name() == null || categoryRequest.name().isBlank()) {
            throw new RuntimeException("خطا اسمی برای ثبت وجود ندارد");
        }
        if (categoryRepository.existsByNameIgnoreCase(categoryRequest.name())) {
            throw new RuntimeException("این اسم از قبل وجود دارد !");
        }
        Category category = categoryRepository.save(categoryMapper.toEntity(categoryRequest));
        return categoryMapper.toResponse(category);
    }

    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("چیزی یافت نشد"));
        return categoryMapper.toResponse(category);

    }

    public Page<CategoryResponse> findAll(Pageable pageable) {
        if (categoryRepository.findAll().isEmpty()){
            throw new IllegalArgumentException();
        }
      Page<Category>categoryPage = categoryRepository.findAll(pageable);
        return categoryPage.map(category -> categoryMapper.toResponse(category));

    }

    public CategoryResponse editName(Long id, CategoryRequest categoryRequest) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("چیزی پیدا نشد"));
        boolean nameNotOk = categoryRequest.name() == null || categoryRepository.existsByNameIgnoreCase(categoryRequest.name().trim())|| categoryRepository.existsByNameContainIgnoreCase(categoryRequest.name());
        if (nameNotOk) {
            throw new RuntimeException("اسم خالی یا تکراری است");
        }
        category.setName(categoryRequest.name());
        Category newCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(newCategory);
    }
}
