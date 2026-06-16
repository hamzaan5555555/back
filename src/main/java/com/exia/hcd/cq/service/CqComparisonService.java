package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.ComparisonResultDto;
import com.exia.hcd.cq.dto.FieldDiffDto;
import com.exia.hcd.cq.dto.ReceiptJsonDto;
import com.exia.hcd.cq.dto.ItemDto;
import com.exia.hcd.cq.dto.DataDto;
import com.exia.hcd.cq.dto.ShopDto;
import com.exia.hcd.cq.dto.ProductDto;
import com.exia.hcd.cq.entity.QualityControl;
import com.exia.hcd.cq.repository.QualityControlRepository;
import com.exia.hcd.cq.exception.ImageNotFoundException;
import com.exia.hcd.higco.entity.Image;
import com.exia.hcd.higco.entity.Product;
import com.exia.hcd.higco.service.HigcoService;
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
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqComparisonService {

    private final ModerationService moderationService;
    private final HigcoService higcoService; // ✅ كنجيبو منو داتا Prod ديريكت
    private final QualityControlRepository qualityControlRepository;
    private final ObjectMapper objectMapper;

    // ✅ الميثود كتقبل غير uid
    public ComparisonResultDto compare(String uid) {
        log.info("🔍 Comparaison Production vs QC pour uid: {}", uid);

        // 1. ✅ Récupérer Production depuis HIGCO
        Image image = higcoService.getImageByUid(uid)
                .orElseThrow(() -> new ImageNotFoundException(
                        "Image HIGCO non trouvée pour uid: " + uid));

        List<Product> products = higcoService.getProductsByImageId(image.getId());

        // 2. ✅ Récupérer QC depuis hcd_pg
        Receipt qc = moderationService.findByUidAndOperation(uid, "Controle Qualite")
                .orElseThrow(() -> new ImageNotFoundException(
                        "Receipt QC non trouvé pour uid: " + uid));

        // 3. ✅ Construire prodJson depuis HIGCO
        ReceiptJsonDto prodJson = buildJsonFromHigco(image, products);

        // 4. ✅ Désérialiser qcJson depuis hcd_pg
        ReceiptJsonDto qcJson;
        try {
            qcJson = objectMapper.readValue(qc.getJson(), ReceiptJsonDto.class);
        } catch (Exception e) {
            log.error("❌ Erreur désérialisation JSON QC: {}", e.getMessage());
            throw new RuntimeException("Erreur lecture JSON QC: " + e.getMessage());
        }

        // 5. Comparer champ par champ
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

        // 6. Calculer résultat
        int diffCount = differences.size();
        String statusMatch = diffCount == 0 ? "OK" : "KO";
        String flag = diffCount == 0 ? "GREEN" : "RED";

        log.info("✅ Comparaison terminée — Status: {}, Différences: {}", statusMatch, diffCount);

        // 7. Sauvegarder
        try {
            String diffDetailsJson = objectMapper.writeValueAsString(differences);
            String prodJsonString = objectMapper.writeValueAsString(prodJson);
            String qcJsonString = objectMapper.writeValueAsString(qcJson);

            QualityControl qcToSave = QualityControl.builder()
                    .productionUid(UUID.fromString(uid))
                    .qcUid(UUID.fromString(uid))
                    .operation(image.getOperationsUid()) // ✅ On récupère l'opération depuis l'image HIGCO
                    .statusMatch(statusMatch)
                    .diffCountTotal(diffCount)
                    .diffDetails(diffDetailsJson)
                    .productionJson(prodJsonString)
                    .qcJson(qcJsonString)
                    .sampleDate(LocalDate.now())
                    .createdAt(LocalDateTime.now())
                    .build();

            qualityControlRepository.save(qcToSave);
            log.info("💾 Résultat comparaison sauvegardé");

            // Masquer le ticket QC
            moderationService.updateProcessStatus(uid, "Controle Qualite", 3);
            log.info("✅ Ticket QC masqué");

        } catch (Exception e) {
            log.error("❌ Erreur sauvegarde: {}", e.getMessage());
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

    // ========== UTILS (Comparaison Intelligente) ==========
    private void compareField(String fieldName,
                              Object prodValue,
                              Object qcValue,
                              List<FieldDiffDto> differences) {

        if (!isEqualIntelligent(prodValue, qcValue)) {
            differences.add(FieldDiffDto.builder()
                    .field(fieldName)
                    .prodValue(prodValue)
                    .qcValue(qcValue)
                    .build());
            log.debug("❌ Différence sur {}: prod={} | qc={}", fieldName, prodValue, qcValue);
        }
    }

    private boolean isEqualIntelligent(Object val1, Object val2) {
        // 1. التعامل مع Null والمسافات الخاوية
        String s1 = val1 == null ? "" : String.valueOf(val1).trim();
        String s2 = val2 == null ? "" : String.valueOf(val2).trim();

        if (s1.equals(s2)) {
            return true;
        }

        // 2. التعامل الذكي مع الأرقام (مثلا 6.20 مع 6.2، أو 6,2 مع 6.2)
        try {
            String n1 = s1.replace(",", ".");
            String n2 = s2.replace(",", ".");
            java.math.BigDecimal b1 = new java.math.BigDecimal(n1);
            java.math.BigDecimal b2 = new java.math.BigDecimal(n2);
            if (b1.compareTo(b2) == 0) {
                return true;
            }
        } catch (Exception e) {
            // ماشي أرقام، كندوزو للخطوة الجاية
        }

        // 3. التعامل مع الوقت (مثلا 11:08:00 مع 11:08)
        if (s1.startsWith(s2 + ":") || s2.startsWith(s1 + ":")) {
            return true;
        }

        // 4. التعامل مع التاريخ والوقت (مثلا 2025-05-09 00:00:00 مع 2025-05-09)
        if (s1.startsWith(s2 + " ") || s2.startsWith(s1 + " ")) {
            return true;
        }

        return false;
    }

    // ✅ Construire le JSON Production depuis HIGCO
    private ReceiptJsonDto buildJsonFromHigco(Image image, List<Product> products) {
        ShopDto shop = new ShopDto();
        shop.setSign(image.getSign());
        shop.setSubSign(image.getSubSign());
        shop.setCity(image.getCity());
        shop.setPostalCode(image.getPostalCode());
        shop.setAddress(image.getAddress());
        shop.setPhone(image.getPhone());
        shop.setGeoLocation(image.getGeoLocation());

        DataDto data = new DataDto();
        data.setBuyDate(image.getBuyDate());
        data.setBuyHour(formatBuyHour(image.getBuyHour()));
        data.setArticleCount(image.getArticleCount());
        data.setTotal(image.getTotal());
        data.setTotalMax(image.getTotalMax());
        data.setShop(shop);

        List<ItemDto> items = new ArrayList<>();
        for (Product p : products) {
            ProductDto productDto = new ProductDto();
            productDto.setBrand(p.getBrand());
            productDto.setCategory(p.getCategory());
            productDto.setBrandUid(p.getBrandUid());
            productDto.setCategoryUid(p.getCategoryUid());

            ItemDto item = new ItemDto();
            item.setId(p.getId().toString());
            item.setRawLabel(p.getRawLabel());
            item.setShortLabel(p.getShortLabel());
            item.setQuantity(p.getQuantity());
            item.setUnitPrice(p.getUnitPrice());
            item.setPrice(p.getPrice());
            item.setGtin(p.getGtin());
            item.setProduct(productDto);
            items.add(item);
        }

        ReceiptJsonDto receiptDto = new ReceiptJsonDto();
        receiptDto.setUid(image.getUid());
        receiptDto.setStatus(image.getStatusModeration());
        receiptDto.setProcessReport(image.getProcessReport());
        receiptDto.setDominantLanguage(image.getDominantLanguage());
        receiptDto.setImageUrl(image.getImageUrl());
        receiptDto.setCampaignUid(image.getCampaignUid());
        receiptDto.setData(data);
        receiptDto.setItems(items);
        receiptDto.setBarcodes(new ArrayList<>());

        return receiptDto;
    }

    // ========== MÉTHODES POUR L'INTERFACE REACT ==========

    public List<QualityControl> getAllReports() {
        return qualityControlRepository.findAllByOrderByCreatedAtDesc();
    }

    //CONVERT HEURE
    private String formatBuyHour(String buyHour) {
        if (buyHour == null || buyHour.isEmpty()) return null;
        if (buyHour.length() >= 5) {
            return buyHour.substring(0, 5);
        }
        return buyHour;
    }

    public Optional<QualityControl> getReportByUid(String uid) {
        return qualityControlRepository.findByQcUid(UUID.fromString(uid));
    }
    public List<QualityControl> getAllReportsFiltered(String date, String status) {
        return qualityControlRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(r -> {
                    if (date != null && !date.isEmpty()) {
                        return r.getSampleDate() != null &&
                                r.getSampleDate().toString().equals(date);
                    }
                    return true;
                })
                .filter(r -> {
                    if (status != null && !status.isEmpty()) {
                        return status.equals(r.getStatusMatch());
                    }
                    return true;
                })
                .toList();
    }

    public byte[] exportToCsv(String date, String status) {
        List<QualityControl> reports = getAllReportsFiltered(date, status);

        StringBuilder csv = new StringBuilder();
        csv.append("UID,Operation,Statut,Nb Ecarts,% Champs OK,Date Comparaison\n");

        for (QualityControl r : reports) {
            double pctOk = calculatePctChampOk(r);
            csv.append(String.format("%s,%s,%s,%d,%.1f%%,%s\n",
                    r.getProductionUid(),
                    r.getOperation(),
                    r.getStatusMatch(),
                    r.getDiffCountTotal(),
                    pctOk,
                    r.getCreatedAt() != null ? r.getCreatedAt().toString() : ""));
        }

        try {
            return csv.toString().getBytes("UTF-8");
        } catch (Exception e) {
            return csv.toString().getBytes();
        }
    }

    private double calculatePctChampOk(QualityControl r) {
        int totalFields = 10; // nombre de champs comparés fixes
        int diffCount = r.getDiffCountTotal();
        int okCount = Math.max(0, totalFields - diffCount);
        return Math.round((double) okCount / totalFields * 1000.0) / 10.0;
    }
    public String getImageByUid(String uid) {
        log.info("🖼️ Récupération image pour uid: {}", uid);

        // Récupérer l'image depuis HIGCO
        Image image = higcoService.getImageByUid(uid)
                .orElseThrow(() -> new ImageNotFoundException(
                        "Image non trouvée pour uid: " + uid));

        // Construire le chemin du fichier
        try {
            String imageUrl = image.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                log.info("✅ Image URL trouvée: {}", imageUrl);
                return imageUrl;
            }

            // Si pas d'URL → retourner placeholder en base64
            log.warn("⚠️ Pas d'image disponible pour uid: {}", uid);
            return getPlaceholderBase64();

        } catch (Exception e) {
            log.error("❌ Erreur récupération image: {}", e.getMessage());
            return getPlaceholderBase64();
        }
    }

    private String getPlaceholderBase64() {
        // SVG placeholder encodé en base64
        String svg = """
        <svg xmlns="http://www.w3.org/2000/svg" width="400" height="300">
            <rect width="400" height="300" fill="#f3f4f6"/>
            <text x="200" y="130" text-anchor="middle" 
                  font-family="system-ui" font-size="40" fill="#d1d5db">🖼️</text>
            <text x="200" y="170" text-anchor="middle" 
                  font-family="system-ui" font-size="14" fill="#9ca3af">
                Image non disponible
            </text>
            <text x="200" y="195" text-anchor="middle" 
                  font-family="system-ui" font-size="12" fill="#d1d5db">
                Fichier introuvable en local
            </text>
        </svg>
    """;
        return "data:image/svg+xml;base64," +
                java.util.Base64.getEncoder()
                        .encodeToString(svg.getBytes());
    }
}