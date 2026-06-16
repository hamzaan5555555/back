package com.exia.hcd.cq.scheduler;

import com.exia.hcd.cq.dto.SamplingConfigDto;
import com.exia.hcd.cq.service.CqConfigService;
import com.exia.hcd.cq.service.CqMappingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CqScheduler {

    private final CqMappingService cqMappingService;
    private final CqConfigService cqConfigService;

    // ==========================================
    // Sélection échantillon automatique
    // Tourne chaque jour à 13:00 (Pour le TEST)
    // ==========================================
    @Scheduled(cron = "0 0 13 * * *") // 👈 التغيير دار هنا
    public void scheduleDailySample() {
        log.info("⏰ [SCHEDULER] Démarrage sélection automatique échantillon QC...");

        try {
            SamplingConfigDto config = cqConfigService.getSamplingConfig();

            // Vérifier si J+1 est activé
            if (!Boolean.TRUE.equals(config.getJplus1Enabled())) {
                log.info("⏸ [SCHEDULER] J+1 désactivé — sélection annulée");
                return;
            }

            // Calculer la date J-1 (hier = ce qui a été traité hier en prod)
            LocalDate targetDate = LocalDate.now().minusDays(
                    config.getJplus1Days() != null ? config.getJplus1Days() : 1
            );

            // Vérifier si aujourd'hui est un weekend
            DayOfWeek today = LocalDate.now().getDayOfWeek();
            if (Boolean.TRUE.equals(config.getWeekendForwardEnabled())) {
                if (today == DayOfWeek.SATURDAY || today == DayOfWeek.SUNDAY) {
                    log.info("📅 [SCHEDULER] Aujourd'hui est weekend — exécution annulée (WeekendForward actif)");
                    return;
                }
            }

            // Vérifier si aujourd'hui est un jour férié
            if (cqConfigService.isHoliday(LocalDate.now())) {
                log.info("🏖 [SCHEDULER] Aujourd'hui est jour férié — exécution annulée");
                return;
            }

            // Vérifier si la date cible est un jour férié
            if (cqConfigService.isHoliday(targetDate)) {
                log.warn("⚠️ [SCHEDULER] La date cible {} est un jour férié", targetDate);
                // On traite quand même mais on log un warning
            }

            log.info("🎯 [SCHEDULER] Sélection échantillon pour la date: {}", targetDate);
            var result = cqMappingService.selectSample(targetDate);

            log.info("✅ [SCHEDULER] Échantillon sélectionné — {} PA QC créées, {} erreurs",
                    result.getSelected(), result.getErrors());

        } catch (Exception e) {
            log.error("❌ [SCHEDULER] Erreur lors de la sélection automatique: {}", e.getMessage(), e);
        }
    }

    // ==========================================
    // Log de santé chaque heure
    // ==========================================
    @Scheduled(cron = "0 0 * * * *")
    public void healthCheck() {
        log.info("💓 [SCHEDULER] Health check — migration-service opérationnel — {}",
                LocalTime.now());
    }
}