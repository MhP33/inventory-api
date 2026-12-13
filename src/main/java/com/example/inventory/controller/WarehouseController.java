package com.example.inventory.controller;

import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.dto.WarehouseResponse;
import com.example.inventory.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {
    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @PostMapping
    public ResponseEntity<WarehouseResponse> postWarehouse(@Valid @RequestBody WarehouseRequest warehouseRequest) {
        WarehouseResponse warehouseAded = warehouseService.createWarehouse(warehouseRequest);
        return ResponseEntity.created(URI.create("/api/warehouses/" + warehouseAded.id())).body(warehouseAded);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseResponse> getById(@PathVariable Long id) {
        WarehouseResponse findedWarehouse = warehouseService.findById(id);
        return ResponseEntity.ok().body(findedWarehouse);
    }
    @GetMapping
    public ResponseEntity<Page<WarehouseResponse>> getAll(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size){

        Page<WarehouseResponse> warehouseList = warehouseService.findAll(page, size);

        return ResponseEntity.ok().body(warehouseList);
    }
    @PutMapping("/{id}")
    public ResponseEntity<WarehouseResponse> updatePut(@PathVariable Long id,
                                                       @Valid @RequestBody WarehouseRequest warehouseRequest ){
        WarehouseResponse response= warehouseService.updatePut(id,warehouseRequest);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<WarehouseResponse> updatePach(@PathVariable Long id,
                                                    @Valid @RequestBody WarehouseRequest warehouseRequest ){
        WarehouseResponse response= warehouseService.updatePatch(id,warehouseRequest);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable Long id){
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.noContent().build();
    }
}
