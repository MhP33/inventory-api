package com.example.inventory.repository;
import com.example.inventory.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    @EntityGraph(attributePaths = {"product" , "warehouse"} )
    Page<StockMovement> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"product" , "warehouse"} )
    Page<StockMovement> findByProductId(Long productId, Pageable pageable);

    @EntityGraph(attributePaths = {"product" , "warehouse"} )
    Optional<StockMovement> findById(Long id);


}

