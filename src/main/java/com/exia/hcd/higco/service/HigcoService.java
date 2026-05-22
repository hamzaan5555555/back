package com.exia.hcd.higco.service;

import com.exia.hcd.higco.entity.Barecode;
import com.exia.hcd.higco.entity.Image;
import com.exia.hcd.higco.entity.Product;
import com.exia.hcd.higco.repository.BarecodeRepository;
import com.exia.hcd.higco.repository.ImageRepository;
import com.exia.hcd.higco.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class HigcoService {

    private final ImageRepository imageRepository;
    private final ProductRepository productRepository;
    private final BarecodeRepository barecodeRepository;

    public List<Image> getAllImages() {
        return imageRepository.findByStatusModerationIsNotNull();
    }

    public Optional<Image> getImageByUid(String uid) {
        return imageRepository.findByUid(uid);
    }

    public List<Product> getProductsByImageId(Long imageId) {
        return productRepository.findByImageIdAndIsDeletedFalse(imageId);
    }

    public List<Barecode> getBarcodesByImageId(Long imageId) {
        return barecodeRepository.findByImageId(imageId);
    }

    // ==========================================
    // MÉTHODES OPTIMISÉES AVEC RANGE DE DATE
    // ==========================================

    public List<Image> getImagesByDate(LocalDate date) {
        return imageRepository.findByCreatedDateRange(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    public List<Image> getPetitsByDate(LocalDate date) {
        return imageRepository.findPetitsByDateRange(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    public List<Image> getMoyensByDate(LocalDate date) {
        return imageRepository.findMoyensByDateRange(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    public List<Image> getGrandsByDate(LocalDate date) {
        return imageRepository.findGrandsByDateRange(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}