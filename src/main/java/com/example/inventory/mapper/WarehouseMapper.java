package com.example.inventory.mapper;

import com.example.inventory.dto.CategoryRequest;
import com.example.inventory.dto.CategoryResponse;
import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.dto.WarehouseResponse;
import com.example.inventory.entity.Category;
import com.example.inventory.entity.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class WarehouseMapper {
    public Warehouse toEntity(WarehouseRequest warehouseRequest) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(warehouseRequest.name());
        warehouse.setLocation(warehouseRequest.location());
        return warehouse;
    }

    public WarehouseResponse toResponse(Warehouse warehouse){
        return new WarehouseResponse(warehouse.getId(), warehouse.getName(), warehouse.getLocation());
    }
}
