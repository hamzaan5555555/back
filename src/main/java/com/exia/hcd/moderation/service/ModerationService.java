package com.exia.hcd.moderation.service;

import com.exia.hcd.moderation.entity.Receipt;
import com.exia.hcd.moderation.repository.ReceiptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModerationService {

    private final ReceiptRepository receiptRepository;

    @Transactional("moderationTransactionManager")
    public Receipt save(Receipt receipt) {
        log.info("💾 Saving receipt: {}", receipt.getUid());
        return receiptRepository.save(receipt);
    }
    @Transactional("moderationTransactionManager")
    public void saveAll(List<Receipt> receipts) {
        log.info("💾 Saving {} receipts en batch", receipts.size());
        receiptRepository.saveAll(receipts);
    }
    public boolean existsByUid(String uid) {
        return receiptRepository.existsByUid(UUID.fromString(uid));
    }

    public boolean existsByUidAndOperation(String uid, String operation) {
        return receiptRepository.existsByUidAndOperation(UUID.fromString(uid), operation);
    }
    // Ajoute cette méthode
    public Optional<Receipt> findByUidAndOperation(String uid, String operation) {
        return receiptRepository.findByUidAndOperation(
                UUID.fromString(uid), operation);
    }
    @Transactional("moderationTransactionManager")
    public void updateProcessStatus(String uid, String operation, Integer processStatus) {
        receiptRepository.findByUidAndOperation(UUID.fromString(uid), operation)
                .ifPresent(receipt -> {
                    receipt.setProcessStatus(processStatus);
                    receiptRepository.save(receipt);
                    log.info("✅ processStatus mis à jour pour uid: {}", uid);
                });
    }
    public long count() {
        return receiptRepository.count();
    }


}