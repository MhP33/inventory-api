package com.example.inventory.service;
import com.example.inventory.dto.ProductCreateRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Product;
import com.example.inventory.exception.CategoryNotFoundException;
import com.example.inventory.exception.RepeatedProductNameException;
import com.example.inventory.mapper.ProductMapper;
import com.example.inventory.repository.CategoryRepository;
import com.example.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    ProductRepository productRepository;

    @Mock
    CategoryRepository categoryRepository;

    @Spy
    ProductMapper mapper;

    @InjectMocks
    ProductService productService;

    @Test
    void testCreateProduct(){
        Category categoryfake =new Category();
        categoryfake.setId(1L);
        categoryfake.setName("elec");

        ProductCreateRequest fakeProduct = new ProductCreateRequest("name",BigDecimal.valueOf(79),100,1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryfake));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response =productService.createProduct(fakeProduct);

        assertEquals("name",response.name());

    }
    @Test
    void createTestExistsName(){
        ProductCreateRequest fakeProduct = new ProductCreateRequest("name",BigDecimal.valueOf(79),100,1L);
        when(productRepository.existsByNameIgnoreCase("name")).thenReturn(true);
        assertThrows(RepeatedProductNameException.class,()->productService.createProduct(fakeProduct));
        verify(productRepository,never()).save(any());
    }

    @Test
    void createProductNoCategoryExsits(){
        ProductCreateRequest fakeProduct = new ProductCreateRequest("name",BigDecimal.valueOf(79),100,1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class,()-> productService.createProduct(fakeProduct));
        verify(productRepository,never()).save(any());

    }


}