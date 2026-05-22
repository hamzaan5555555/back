package com.exia.hcd.higco.repository;

import com.exia.hcd.higco.entity.Barecode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BarecodeRepository extends JpaRepository<Barecode, Long> {
    List<Barecode> findByImageId(Long imageId);
}