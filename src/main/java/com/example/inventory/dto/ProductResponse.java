package com.example.inventory.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, BigDecimal price , int quantity, Long categoryId,String categoryName ) {
}
