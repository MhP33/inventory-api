package com.example.inventory.service;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.entity.Category;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.exception.RepeatedCategoryNameException;
import com.example.inventory.exception.WrongParameterException;
import com.example.inventory.mapper.CategoryMapper;
import com.example.inventory.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;
    @Spy
    private CategoryMapper categoryMapper;
    @InjectMocks
    private CategoryService categoryService;


    @Test
    void findByIdReturnCategoryWhenExistsTest() {

        Category fakeCategory = new Category();
        fakeCategory.setId(1L);
        fakeCategory.setName("watch");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(fakeCategory));

        CategoryResponse response = categoryService.findById(1L);

        assertEquals(1L, response.id());
        assertEquals("watch", response.name());
    }

    @Test
    void findBtThrowsExceptionTest() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () -> categoryService.findById(1L));

    }

    @Test
    void findAllThrowsExceptionTest() {
        assertThrows(WrongParameterException.class, () -> categoryService.findAll(-1, 10));
    }

    @Test
    void createCategoryTest() {
        CategoryRequest request = new CategoryRequest("watch");
        when(categoryRepository.existsByNameIgnoreCase("watch")).thenReturn(true);
        assertThrows(RepeatedCategoryNameException.class, () -> categoryService.createCategory(request));
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createCategoryTestfailed() {
        CategoryRequest request = new CategoryRequest("watch");
        when(categoryRepository.existsByNameIgnoreCase("watch")).thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse added = categoryService.createCategory(request);

        assertEquals("watch",added.name());

        verify(categoryRepository).save(any(Category.class));
    }


}