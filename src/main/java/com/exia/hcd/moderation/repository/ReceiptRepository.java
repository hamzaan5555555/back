package com.exia.hcd.moderation.repository;

import com.exia.hcd.moderation.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    Optional<Receipt> findByUid(UUID uid);
    boolean existsByUid(UUID uid);

    Optional<Receipt> findByUidAndOperation(UUID uid, String operation);
    boolean existsByUidAndOperation(UUID uid, String operation);
}