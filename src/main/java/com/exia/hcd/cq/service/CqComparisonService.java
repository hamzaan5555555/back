package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.ComparisonResultDto;
import com.exia.hcd.cq.dto.FieldDiffDto;
import com.exia.hcd.cq.dto.ReceiptJsonDto;
import com.exia.hcd.cq.dto.ItemDto;
import com.exia.hcd.cq.entity.QualityControl;
import com.exia.hcd.cq.repository.QualityControlRepository;
import com.exia.hcd.cq.exception.ImageNotFoundException;
import com.exia.hcd.moderation.entity.Receipt;
import com.exia.hcd.moderation.service.ModerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqComparisonService {

    private final ModerationService moderationService;
    private final QualityControlRepository qualityControlRepository;
    private final ObjectMapper objectMapper;

    public ComparisonResultDto compare(String uid, String operationProd) {
        log.info("🔍 Comparaison Production vs QC pour uid: {}", uid);

        // 1. Récupérer le receipt Production (FIXED: on passe 'uid' directement en String)
        Receipt prod = moderationService.findByUidAndOperation(uid, operationProd)
                .orElseThrow(() -> new ImageNotFoundException(
                        "Receipt Production non trouvé pour uid: " + uid));

        // 2. Récupérer le receipt QC (FIXED: on passe 'uid' directement en String)
        Receipt qc = moderationService.findByUidAndOperation(uid, "Controle Qualite")
                .orElseThrow(() -> new ImageNotFoundException(
                        "Receipt QC non trouvé pour uid: " + uid));

        // 3. Récupérer les JSON (FIX CLAUDE: Désérialisation manuelle)
        ReceiptJsonDto prodJson;
        ReceiptJsonDto qcJson;

        try {
            // كـنـشدو داك String دياال لاباز دوني وكـنـحولوه لـ DTO بيدينا
            prodJson = objectMapper.readValue(prod.getJson(), ReceiptJsonDto.class);
            qcJson = objectMapper.readValue(qc.getJson(), ReceiptJsonDto.class);
        } catch (Exception e) {
            log.error("❌ Erreur désérialisation JSON: {}", e.getMessage());
            throw new RuntimeException("Erreur lecture JSON: " + e.getMessage());
        }

        // 4. Comparer champ par champ
        List<FieldDiffDto> differences = new ArrayList<>();

        // ========== HEADER ==========
        compareField("data.buyDate",
                prodJson.getData() != null ? prodJson.getData().getBuyDate() : null,
                qcJson.getData() != null ? qcJson.getData().getBuyDate() : null,
                differences);

        compareField("data.buyHour",
                prodJson.getData() != null ? prodJson.getData().getBuyHour() : null,
                qcJson.getData() != null ? qcJson.getData().getBuyHour() : null,
                differences);

        compareField("data.total",
                prodJson.getData() != null ? prodJson.getData().getTotal() : null,
                qcJson.getData() != null ? qcJson.getData().getTotal() : null,
                differences);

        compareField("data.totalMax",
                prodJson.getData() != null ? prodJson.getData().getTotalMax() : null,
                qcJson.getData() != null ? qcJson.getData().getTotalMax() : null,
                differences);

        compareField("data.articleCount",
                prodJson.getData() != null ? prodJson.getData().getArticleCount() : null,
                qcJson.getData() != null ? qcJson.getData().getArticleCount() : null,
                differences);

        // ========== SHOP ==========
        if (prodJson.getData() != null && qcJson.getData() != null) {
            compareField("data.shop.sign",
                    prodJson.getData().getShop() != null ? prodJson.getData().getShop().getSign() : null,
                    qcJson.getData().getShop() != null ? qcJson.getData().getShop().getSign() : null,
                    differences);

            compareField("data.shop.city",
                    prodJson.getData().getShop() != null ? prodJson.getData().getShop().getCity() : null,
                    qcJson.getData().getShop() != null ? qcJson.getData().getShop().getCity() : null,
                    differences);

            compareField("data.shop.postalCode",
                    prodJson.getData().getShop() != null ? prodJson.getData().getShop().getPostalCode() : null,
                    qcJson.getData().getShop() != null ? qcJson.getData().getShop().getPostalCode() : null,
                    differences);

            compareField("data.shop.address",
                    prodJson.getData().getShop() != null ? prodJson.getData().getShop().getAddress() : null,
                    qcJson.getData().getShop() != null ? qcJson.getData().getShop().getAddress() : null,
                    differences);

            compareField("data.shop.phone",
                    prodJson.getData().getShop() != null ? prodJson.getData().getShop().getPhone() : null,
                    qcJson.getData().getShop() != null ? qcJson.getData().getShop().getPhone() : null,
                    differences);
        }

        // ========== ITEMS (LIGNES PRODUIT) ==========
        List<ItemDto> prodItems = prodJson.getItems() != null ? prodJson.getItems() : new ArrayList<>();
        List<ItemDto> qcItems = qcJson.getItems() != null ? qcJson.getItems() : new ArrayList<>();

        int maxItems = Math.max(prodItems.size(), qcItems.size());
        for (int i = 0; i < maxItems; i++) {
            ItemDto prodItem = i < prodItems.size() ? prodItems.get(i) : null;
            ItemDto qcItem = i < qcItems.size() ? qcItems.get(i) : null;

            String prefix = "items[" + i + "]";

            compareField(prefix + ".rawLabel",
                    prodItem != null ? prodItem.getRawLabel() : null,
                    qcItem != null ? qcItem.getRawLabel() : null,
                    differences);

            compareField(prefix + ".quantity",
                    prodItem != null ? prodItem.getQuantity() : null,
                    qcItem != null ? qcItem.getQuantity() : null,
                    differences);

            compareField(prefix + ".unitPrice",
                    prodItem != null ? prodItem.getUnitPrice() : null,
                    qcItem != null ? qcItem.getUnitPrice() : null,
                    differences);

            compareField(prefix + ".price",
                    prodItem != null ? prodItem.getPrice() : null,
                    qcItem != null ? qcItem.getPrice() : null,
                    differences);
        }

        // 5. Calculer le résultat
        int diffCount = differences.size();
        String statusMatch = diffCount == 0 ? "OK" : "KO";
        String flag = diffCount == 0 ? "GREEN" : "RED";

        log.info("✅ Comparaison terminée — Status: {}, Différences: {}", statusMatch, diffCount);

        // 6. Sauvegarde dans la base de données
        try {
            QualityControl qcToSave = QualityControl.builder()
                    .productionUid(UUID.fromString(uid))
                    .qcUid(UUID.fromString(uid))
                    .operation(operationProd)
                    .statusMatch(statusMatch)
                    .diffCountTotal(diffCount)
                    .diffDetails(differences)
                    .productionJson(prodJson)
                    .qcJson(qcJson)
                    .sampleDate(LocalDate.now())
                    .createdAt(LocalDateTime.now())
                    .build();

            qualityControlRepository.save(qcToSave);
            log.info("💾 Résultat comparaison sauvegardé avec succès dans la table quality_control");
        } catch (Exception e) {
            log.error("❌ Erreur lors de la sauvegarde: {}", e.getMessage());
        }

        return ComparisonResultDto.builder()
                .uid(uid)
                .statusMatch(statusMatch)
                .flag(flag)
                .diffCountTotal(diffCount)
                .differences(differences)
                .comparedAt(LocalDateTime.now().toString())
                .build();
    }

    // ========== UTILS ==========
    private void compareField(String fieldName,
                              Object prodValue,
                              Object qcValue,
                              List<FieldDiffDto> differences) {
        if (!Objects.equals(
                normalize(prodValue),
                normalize(qcValue))) {
            differences.add(FieldDiffDto.builder()
                    .field(fieldName)
                    .prodValue(prodValue)
                    .qcValue(qcValue)
                    .build());
            log.debug("❌ Différence sur {}: prod={} | qc={}", fieldName, prodValue, qcValue);
        }
    }

    private String normalize(Object value) {
        if (value == null) return "";
        return value.toString().trim();
    }
}