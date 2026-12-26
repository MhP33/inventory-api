package com.example.inventory.repository;

import com.example.inventory.entity.RefreshToken;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {

    @EntityGraph(attributePaths = "user")
    Optional<RefreshToken> findByToken(String token);


}
