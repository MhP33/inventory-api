package com.example.inventory.controller;
import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/stock-movements")
public class StockMovementController {
    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping
    public ResponseEntity<StockMovementResponse> stockMovement(@Valid @RequestBody StockMovementRequest request) {
        StockMovementResponse response = stockMovementService.stockMovement(request);
        return ResponseEntity.created(URI.create("/api/stock-movements/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockMovementResponse> getMovementById(@PathVariable Long id) {
        StockMovementResponse response = stockMovementService.findById(id);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping
    public ResponseEntity<Page<StockMovementResponse>> getMovementDefault(@RequestParam(required = false) Long productId,
                                                                          @RequestParam(defaultValue = "0") int page,
                                                                          @RequestParam(defaultValue = "10") int size){
        Page<StockMovementResponse> response = stockMovementService.findAll(productId,page,size);
        return ResponseEntity.ok().body(response);

    }


}
