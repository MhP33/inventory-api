package com.example.inventory.repository;

import com.example.inventory.entity.Warehouse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse,Long> {
    boolean existsByNameIgnoreCase( String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
