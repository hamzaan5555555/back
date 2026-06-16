package com.exia.hcd.cq.repository;

import com.exia.hcd.cq.entity.SamplingConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SamplingConfigRepository extends JpaRepository<SamplingConfig, Long> {
    // Toujours une seule config — on prend la première
}