package com.exia.hcd.higco.repository;

import com.exia.hcd.higco.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByImageIdAndIsDeletedFalse(Long imageId);
}