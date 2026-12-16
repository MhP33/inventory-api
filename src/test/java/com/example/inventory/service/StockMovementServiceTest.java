package com.example.inventory.service;

import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.entity.*;
import com.example.inventory.exception.ProductNotFoundException;
import com.example.inventory.exception.StockLowException;
import com.example.inventory.exception.WarehouseNotFoundException;
import com.example.inventory.mapper.StockMovementMapper;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.WarehouseRepository;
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
class StockMovementServiceTest {
    @Mock
    ProductRepository productRepository;

    @Mock
    WarehouseRepository warehouseRepository;

    @Mock
    StockMovementRepository stockMovementRepository;

    @Spy
    StockMovementMapper mapper;

    @InjectMocks
    StockMovementService stockMovementService;

    @Test
    void createStockMovement_in_wheninputOk() {
        Product fakeProduct = new Product();
        fakeProduct.setName("ps5");
        fakeProduct.setPrice(BigDecimal.valueOf(100));
        fakeProduct.setQuantity(5);
        Warehouse fakeWarehouse = new Warehouse();
        fakeWarehouse.setName("abuzar");
        StockMovementRequest request = new StockMovementRequest(1L, 2L, MovementType.IN, 10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(fakeProduct));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.of(fakeWarehouse));
        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        StockMovementResponse response = stockMovementService.stockMovement(request);


        assertEquals(15, fakeProduct.getQuantity());
        assertEquals(MovementType.IN, response.type());


        verify(stockMovementRepository).save(any(StockMovement.class));

    }

    @Test
    void createStockMovement_out_wheninputOk() {
        Product fakeProduct = new Product();
        fakeProduct.setName("ps5");
        fakeProduct.setPrice(BigDecimal.valueOf(100));
        fakeProduct.setQuantity(15);
        Warehouse fakeWarehouse = new Warehouse();
        fakeWarehouse.setName("abuzar");
        StockMovementRequest request = new StockMovementRequest(1L, 2L, MovementType.OUT, 3);
        when(productRepository.findById(1L)).thenReturn(Optional.of(fakeProduct));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.of(fakeWarehouse));
        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        StockMovementResponse response = stockMovementService.stockMovement(request);


        assertEquals(12, fakeProduct.getQuantity());
        assertEquals(MovementType.OUT, response.type());


        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void createStockMovement_out_wheninputandoutidEven() {
        Product fakeProduct = new Product();
        fakeProduct.setName("ps5");
        fakeProduct.setPrice(BigDecimal.valueOf(100));
        fakeProduct.setQuantity(12);
        Warehouse fakeWarehouse = new Warehouse();
        fakeWarehouse.setName("abuzar");
        StockMovementRequest request = new StockMovementRequest(1L, 2L, MovementType.OUT, 12);
        when(productRepository.findById(1L)).thenReturn(Optional.of(fakeProduct));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.of(fakeWarehouse));
        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        StockMovementResponse response = stockMovementService.stockMovement(request);


        assertEquals(0, fakeProduct.getQuantity());
        assertEquals(MovementType.OUT, response.type());


        verify(stockMovementRepository).save(any(StockMovement.class));

    }

    @Test
    void createStockMovement_out_WhenStockLow() {
        Product fakeProduct = new Product();
        fakeProduct.setName("xbox");
        fakeProduct.setPrice(BigDecimal.valueOf(95));
        fakeProduct.setQuantity(12);
        Warehouse fakeWarehouse = new Warehouse();
        fakeWarehouse.setName("enghelab");
        StockMovementRequest request = new StockMovementRequest(1L, 2L, MovementType.OUT, 20);
        when(productRepository.findById(1L)).thenReturn(Optional.of(fakeProduct));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.of(fakeWarehouse));

        assertThrows(StockLowException.class, () -> stockMovementService.stockMovement(request));
        verify(stockMovementRepository,never()).save(any());

    }

    @Test
    void createStockMovement_InOrOut_WhenProductNotFound(){

        StockMovementRequest request = new StockMovementRequest(1L,2L,MovementType.OUT,9);
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,()-> stockMovementService.stockMovement(request));
        verify(stockMovementRepository,never()).save(any());

    }

    @Test
    void createStockMovement_InOrOut_WhenWarehouseNotFound(){
        Product fakeProduct = new Product();
        fakeProduct.setName("xbox");
        fakeProduct.setPrice(BigDecimal.valueOf(95));
        fakeProduct.setQuantity(12);

        StockMovementRequest request = new StockMovementRequest(1L,2L,MovementType.OUT,60);
        when(productRepository.findById(1L)).thenReturn(Optional.of(fakeProduct));
        when(warehouseRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(WarehouseNotFoundException.class,()-> stockMovementService.stockMovement(request));
        verify(stockMovementRepository,never()).save(any());

    }



}