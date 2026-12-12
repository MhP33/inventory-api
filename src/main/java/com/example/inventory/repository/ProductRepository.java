package com.example.inventory.repository;

import com.example.inventory.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository< Product, Long> {
    boolean existsByNameIgnoreCase( String name);

    boolean existsByNameIgnoreCaseAndIdNot( String name, Long id);

    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);
}
