package com.example.inventory.service;

import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.entity.MovementType;
import com.example.inventory.entity.Product;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.entity.Warehouse;
import com.example.inventory.exception.*;
import com.example.inventory.mapper.StockMovementMapper;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockMovementRepository;
import com.example.inventory.repository.WarehouseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockMovementService {
    private final StockMovementRepository stockMovementRepo;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

    public StockMovementService(StockMovementRepository stockMovementRepo, WarehouseRepository warehouseRepository, ProductRepository productRepository, StockMovementMapper stockMovementMapper) {
        this.stockMovementRepo = stockMovementRepo;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.stockMovementMapper = stockMovementMapper;
    }

    @Transactional
    public StockMovementResponse stockMovement(StockMovementRequest request) {
        Product product = productRepository.findById(request.productId()).orElseThrow(() -> new ProductNotFoundException(request.productId()));
        Warehouse warehouse = warehouseRepository.findById(request.warehouseId()).orElseThrow(() -> new WarehouseNotFoundException(request.warehouseId()));
        StockMovement stockMovement = stockMovementMapper.toEntity(request);
        switch (request.type()) {
            case IN -> {
                int productNewQuantity = product.getQuantity() + request.amount();
                product.setQuantity(productNewQuantity);
            }
            case OUT -> {
                if (request.amount() <= product.getQuantity()) {
                    int productNewQuantity = product.getQuantity() - request.amount();
                    product.setQuantity(productNewQuantity);
                } else {
                    throw new StockLowException(product.getQuantity(), request.amount());
                }
            }
        }
        stockMovement.setWarehouse(warehouse);
        stockMovement.setProduct(product);
        StockMovement stockAdded = stockMovementRepo.save(stockMovement);
        return stockMovementMapper.toResponse(stockAdded);
    }


    @Transactional(readOnly = true)
    public StockMovementResponse findById(Long inputId) {
        StockMovement stockMovement = stockMovementRepo.findById(inputId).orElseThrow(() -> new StockMovementNotFoundException(inputId));
        return stockMovementMapper.toResponse(stockMovement);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findAll(Long productId, int page, int size) {
        Sort sort = Sort.by("createdAt").descending().and(Sort.by("id").descending());
        if (page < 0 || size <= 0) {
            throw new WrongParameterException("page must be 0 or greater and size must be at least 1");
        }
        int safeSize = Math.min(size, 20);
        Pageable pageable = PageRequest.of(page, safeSize, sort);
        Page<StockMovement> stockMovements;

        if (productId != null && !productRepository.existsById(productId)){
            throw new ProductNotFoundException(productId);
        }
        if (productId != null) {
            stockMovements = stockMovementRepo.findByProductId(productId,pageable);
        }else { stockMovements = stockMovementRepo.findAll(pageable); }
        return stockMovements.map(movement -> stockMovementMapper.toResponse(movement));
    }
}
