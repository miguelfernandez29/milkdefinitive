package com.example.app.repository;

import com.example.app.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p.id, p.name FROM Product p")
    List<Object[]> findAllForLookup();

    @Query("SELECT p.price FROM Product p WHERE p.id = :productId")
    Optional<BigDecimal> findPriceById(@Param("productId") Long productId);
}