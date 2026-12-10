package com.example.inventory.repository;

import com.example.inventory.entity.Product;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository< Product, Long> {
    boolean existsByNameIgnoreCase( String name);

    boolean existsByNameIgnoreCaseAndIdNot( String name, Long id);
}
