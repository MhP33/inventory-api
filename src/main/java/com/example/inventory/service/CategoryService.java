package com.example.inventory.service;
import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.entity.Category;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.exception.RepeatedCategoryNameException;
import com.example.inventory.exception.WrongParameterException;
import com.example.inventory.mapper.CategoryMapper;
import com.example.inventory.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {

        if (categoryRepository.existsByNameIgnoreCase(categoryRequest.name())) {
            throw new RepeatedCategoryNameException(categoryRequest.name());
        }
        Category category = categoryRepository.save(categoryMapper.toEntity(categoryRequest));
        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
        return categoryMapper.toResponse(category);

    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> findAll(int page, int size) {
        if (page <0 || size<=0){
            throw new WrongParameterException("invalid page and size input shouldn't be negative and be size must be more than 1");
        }
        int safeSize = Math.min(size,50);
        Sort sort = Sort.by("id").descending();
        Pageable pageable = PageRequest.of(page,safeSize,sort);
        Page<Category> categoryPage = categoryRepository.findAll(pageable);
        return categoryPage.map(category -> categoryMapper.toResponse(category));

    }

    @Transactional
    public CategoryResponse editName(Long id, CategoryRequest categoryRequest) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
        boolean nameNotOk = categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryRequest.name(), id);
        if (nameNotOk) {
            throw new RepeatedCategoryNameException(categoryRequest.name());
        }
        category.setName(categoryRequest.name());
        Category newCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(newCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
        categoryRepository.delete(category);
    }
}
