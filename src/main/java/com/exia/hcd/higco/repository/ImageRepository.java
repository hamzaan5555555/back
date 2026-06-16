package com.exia.hcd.higco.repository;

import com.exia.hcd.higco.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {

    Optional<Image> findByUid(String uid);

    List<Image> findByStatusModerationIsNotNull();

    @Query("SELECT i FROM Image i WHERE i.createdDate >= :startOfDay AND i.createdDate < :nextDay AND i.statusModeration IS NOT NULL AND i.uid IS NOT NULL AND i.uid != ''")
    List<Image> findByCreatedDateRange(@Param("startOfDay") LocalDateTime startOfDay, @Param("nextDay") LocalDateTime nextDay);

    // ✅ Petits tickets < 20 lignes
    @Query("""
        SELECT i FROM Image i
        LEFT JOIN Product p ON p.image = i AND p.isDeleted = false
        WHERE i.createdDate >= :startOfDay AND i.createdDate < :nextDay
        AND i.statusModeration IS NOT NULL
        AND i.uid IS NOT NULL AND i.uid != ''  
        GROUP BY i
        HAVING COUNT(p) < 20
    """)
    List<Image> findPetitsByDateRange(@Param("startOfDay") LocalDateTime startOfDay, @Param("nextDay") LocalDateTime nextDay);

    // ✅ Moyens tickets 20-40 lignes
    @Query("""
        SELECT i FROM Image i
        JOIN Product p ON p.image = i AND p.isDeleted = false
        WHERE i.createdDate >= :startOfDay AND i.createdDate < :nextDay
        AND i.statusModeration IS NOT NULL
        AND i.uid IS NOT NULL AND i.uid != ''  
        GROUP BY i
        HAVING COUNT(p) BETWEEN 20 AND 40
    """)
    List<Image> findMoyensByDateRange(@Param("startOfDay") LocalDateTime startOfDay, @Param("nextDay") LocalDateTime nextDay);

    // ✅ Grands tickets 41-100 lignes
    @Query("""
        SELECT i FROM Image i
        JOIN Product p ON p.image = i AND p.isDeleted = false
        WHERE i.createdDate >= :startOfDay AND i.createdDate < :nextDay
        AND i.statusModeration IS NOT NULL
        AND i.uid IS NOT NULL AND i.uid != ''   
        GROUP BY i
        HAVING COUNT(p) BETWEEN 41 AND 100
    """)
    List<Image> findGrandsByDateRange(@Param("startOfDay") LocalDateTime startOfDay, @Param("nextDay") LocalDateTime nextDay);
}