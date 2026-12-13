package com.example.inventory.mapper;
import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {
    public StockMovement toEntity(StockMovementRequest request){
        StockMovement stockMovement = new StockMovement();
        stockMovement.setAmount(request.amount());
        stockMovement.setMovementType(request.type());
        return stockMovement;
    }
    public StockMovementResponse toResponse(StockMovement sM){
        return new StockMovementResponse(sM.getId(),sM.getProduct().getId(), sM.getProduct().getName(), sM.getWarehouse().getId(),sM.getWarehouse().getName(),sM.getMovementType(),sM.getAmount(),sM.getCreatedAt());
    }
}
