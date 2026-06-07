package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.*;
import com.exia.hcd.cq.exception.ImageNotFoundException;
import com.exia.hcd.cq.exception.MigrationException;
import com.exia.hcd.higco.entity.Barecode;
import com.exia.hcd.higco.entity.Image;
import com.exia.hcd.higco.entity.Product;
import com.exia.hcd.higco.service.HigcoService;
import com.exia.hcd.moderation.entity.Receipt;
import com.exia.hcd.moderation.service.ModerationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqMappingService {

    private final HigcoService higcoService;
    private final ModerationService moderationService;
    private final ObjectMapper objectMapper;

    // ==========================================
    // 1. MIGRATION COMPLÈTE
    // ==========================================
    public void migrateAll() {
        log.info("🚀 Démarrage migration HIGCO → PG");

        List<Image> images = higcoService.getAllImages();
        log.info("📊 {} images trouvées", images.size());

        List<Receipt> receiptsBatch = new ArrayList<>();
        int success = 0;
        int errors = 0;
        int skipped = 0;

        for (Image image : images) {
            try {
                if (moderationService.existsByUidAndOperation(image.getUid(), image.getOperationsUid())) {
                    skipped++;
                    continue;
                }

                List<Product> products = higcoService.getProductsByImageId(image.getId());
                List<Barecode> barecodes = higcoService.getBarcodesByImageId(image.getId());

                receiptsBatch.add(buildReceipt(image, products, barecodes,
                        image.getOperationsUid(),
                        image.getStatusModeration(),
                        3));

                if (receiptsBatch.size() == 100) {
                    moderationService.saveAll(receiptsBatch);
                    success += receiptsBatch.size();
                    log.info("💾 Batch de 100 sauvegardé. Total: {}", success);
                    receiptsBatch.clear();
                }

            } catch (Exception e) {
                errors++;
                log.error("❌ Erreur {}: {}", image.getUid(), e.getMessage());
            }
        }

        if (!receiptsBatch.isEmpty()) {
            moderationService.saveAll(receiptsBatch);
            success += receiptsBatch.size();
        }

        log.info("✅ Migration terminée — Succès: {}, Ignorés: {}, Erreurs: {}",
                success, skipped, errors);
    }

    // ==========================================
    // 2. MIGRATION D'UNE SEULE IMAGE
    // ==========================================
    public String migrateOne(String uid) {
        log.info("🔄 Migration image: {}", uid);

        Image image = higcoService.getImageByUid(uid)
                .orElseThrow(() -> new ImageNotFoundException(uid));

        if (moderationService.existsByUidAndOperation(uid, image.getOperationsUid())) {
            throw new MigrationException("Image " + uid + " déjà migrée !");
        }

        List<Product> products = higcoService.getProductsByImageId(image.getId());
        List<Barecode> barecodes = higcoService.getBarcodesByImageId(image.getId());

        moderationService.save(buildReceipt(image, products, barecodes,
                image.getOperationsUid(),
                image.getStatusModeration(),
                3));

        log.info("✅ Receipt {} migré avec {} produits", uid, products.size());
        return "Image " + uid + " migrée avec succès ✅";
    }

    // ==========================================
    // 3. SÉLECTION ÉCHANTILLON 1% QC
    // ==========================================
    @Transactional
    public SampleResultDto selectSample(LocalDate date) {
        log.info("🎯 Sélection échantillon QC pour le jour: {}", date);

        List<Image> petits = higcoService.getPetitsByDate(date);
        List<Image> moyens = higcoService.getMoyensByDate(date);
        List<Image> grands = higcoService.getGrandsByDate(date);

        int totalEligible = petits.size() + moyens.size() + grands.size();

        log.info("📋 Stratification — Petits: {}, Moyens: {}, Grands: {}",
                petits.size(), moyens.size(), grands.size());

        if (totalEligible == 0) {
            throw new ImageNotFoundException(
                    "Aucune image éligible pour la date: " + date);
        }

        int sampleSize = Math.max(1, (int) Math.ceil(totalEligible * 0.01));
        log.info("🎯 Taille échantillon 1%: {} sur {}", sampleSize, totalEligible);

        int nbPetits = (int) Math.round(sampleSize * (double) petits.size() / totalEligible);
        int nbMoyens = (int) Math.round(sampleSize * (double) moyens.size() / totalEligible);
        int nbGrands = Math.max(0, sampleSize - nbPetits - nbMoyens);

        log.info("📊 Répartition — Petits: {}, Moyens: {}, Grands: {}",
                nbPetits, nbMoyens, nbGrands);

        List<Image> sample = new ArrayList<>();
        sample.addAll(selectRandom(petits, nbPetits));
        sample.addAll(selectRandom(moyens, nbMoyens));
        sample.addAll(selectRandom(grands, nbGrands));

        List<Receipt> receipts = new ArrayList<>();
        int errors = 0;

        for (Image image : sample) {
            try {
                if (!moderationService.existsByUidAndOperation(
                        image.getUid(), image.getOperationsUid())) {
                    List<Product> products = higcoService.getProductsByImageId(image.getId());
                    List<Barecode> barecodes = higcoService.getBarcodesByImageId(image.getId());
                    receipts.add(buildReceipt(image, products, barecodes,
                            image.getOperationsUid(),
                            "RECEIPT",
                            1));
                }

                if (!moderationService.existsByUidAndOperation(
                        image.getUid(), "Controle Qualite")) {
                    List<Product> products = higcoService.getProductsByImageId(image.getId());
                    List<Barecode> barecodes = higcoService.getBarcodesByImageId(image.getId());
                    receipts.add(buildReceipt(image, products, barecodes,
                            "Controle Qualite",
                            "HUMAN_PROCESSED",
                            1));
                }
            } catch (Exception e) {
                errors++;
                log.error("❌ Erreur {}: {}", image.getUid(), e.getMessage());
            }
        }

        if (!receipts.isEmpty()) {
            moderationService.saveAll(receipts);
            log.info("💾 {} receipts (Prod et QC) sauvegardés", receipts.size());
        }

        List<String> uidsList = receipts.stream()
                .map(r -> r.getUid().toString())
                .distinct()
                .toList();

        return SampleResultDto.builder()
                .date(date.toString())
                .processedAt(LocalDate.now().toString())
                .totalEligible(totalEligible)
                .sampleSize(sampleSize)
                .selected(receipts.size())
                .errors(errors)
                .selectedUids(uidsList)
                .repartition(RepartitionDto.builder()
                        .petits(nbPetits)
                        .moyens(nbMoyens)
                        .grands(nbGrands)
                        .build())
                .build();
    }

    public int getMigratedCount() {
        return (int) moderationService.count();
    }

    // ==========================================
    // UTILS
    // ==========================================
    private Receipt buildReceipt(Image image) {
        return this.buildReceipt(
                image,
                image.getProducts(),
                image.getBarecodes(),
                "Controle Qualite",
                "HUMAN_PROCESSED",
                1);
    }

    private Receipt buildReceipt(Image image,
                                 List<Product> products,
                                 List<Barecode> barecodes,
                                 String operation,
                                 String status,
                                 Integer processStatus) {

        ReceiptJsonDto jsonDto = buildJsonDto(image, products, barecodes);

        // ✅ Convertir DTO en String JSON
        String jsonString;
        try {
            jsonString = objectMapper.writeValueAsString(jsonDto);
        } catch (Exception e) {
            log.error("❌ Erreur conversion JSON: {}", e.getMessage());
            jsonString = "{}";
        }

        return Receipt.builder()
                .uid(UUID.fromString(image.getUid()))
                .fileName(image.getName())
                .fileType(image.getImageType())
                .filePageCount(parseInteger(image.getPageCount()))
                .operation(operation)
                .status(status)
                .createdAt(LocalDateTime.now())
                .updateAt(LocalDateTime.now())
                .sendBy(image.getSendBy())
                .isCurrent(true)
                .version(1)
                .processStatus(processStatus)
                .json(jsonString) // ✅ String
                .build();
    }

    private ReceiptJsonDto buildJsonDto(Image image,
                                        List<Product> products,
                                        List<Barecode> barecodes) {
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
        data.setBuyHour(image.getBuyHour());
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

        List<BarcodeDto> barcodeList = new ArrayList<>();
        for (Barecode b : barecodes) {
            BarcodeDto barcode = new BarcodeDto();
            barcode.setType(b.getType());
            barcode.setData(b.getData());
            barcodeList.add(barcode);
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
        receiptDto.setBarcodes(barcodeList);

        return receiptDto;
    }

    private <T> List<T> selectRandom(List<T> list, int n) {
        if (n <= 0 || list.isEmpty()) return new ArrayList<>();
        if (n >= list.size()) return new ArrayList<>(list);
        List<T> copy = new ArrayList<>(list);
        Collections.shuffle(copy);
        return copy.subList(0, n);
    }

    private Integer parseInteger(Object val) {
        if (val == null) return null;
        try {
            return Integer.parseInt(val.toString());
        } catch (Exception e) {
            return null;
        }
    }
}