package com.exia.hcd.cq.repository;

import com.exia.hcd.cq.entity.QualityControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QualityControlRepository extends JpaRepository<QualityControl, Long> {
    Optional<QualityControl> findByProductionUid(UUID productionUid);
    List<QualityControl> findAllByOrderByCreatedAtDesc();
    boolean existsByProductionUid(UUID productionUid);

    // ✅ زدناها باش نجبدو روپور واحد في React
    Optional<QualityControl> findByQcUid(UUID qcUid);
}