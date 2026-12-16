package com.example.inventory.mapper;

import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.entity.MovementType;
import com.example.inventory.entity.StockMovement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StockMovementMapperTest {
    @Test
    void toEntity_mapsTest() {
        StockMovementMapper mapper = new StockMovementMapper();
        StockMovementRequest request = new StockMovementRequest(1L, 2L, MovementType.IN, 15);

        StockMovement result = mapper.toEntity(request);
        assertEquals(15, request.amount());
        assertEquals(MovementType.IN, result.getMovementType());
    }
}