package com.exia.hcd.cq.service;

import com.exia.hcd.cq.dto.HolidayDto;
import com.exia.hcd.cq.dto.SamplingConfigDto;
import com.exia.hcd.cq.entity.Holiday;
import com.exia.hcd.cq.entity.SamplingConfig;
import com.exia.hcd.cq.repository.HolidayRepository;
import com.exia.hcd.cq.repository.SamplingConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CqConfigService {

    private final SamplingConfigRepository samplingConfigRepository;
    private final HolidayRepository holidayRepository;

    // ==========================================
    // SAMPLING CONFIG
    // ==========================================
    public SamplingConfigDto getSamplingConfig() {
        SamplingConfig config = samplingConfigRepository.findAll()
                .stream().findFirst()
                .orElseGet(this::createDefaultConfig);
        return toDto(config);
    }

    @Transactional("moderationTransactionManager")
    public SamplingConfigDto updateSamplingConfig(SamplingConfigDto dto) {
        SamplingConfig config = samplingConfigRepository.findAll()
                .stream().findFirst()
                .orElseGet(this::createDefaultConfig);

        config.setSamplingRate(dto.getSamplingRate());
        config.setMinSampleSize(dto.getMinSampleSize());
        config.setMaxLinesExcluded(dto.getMaxLinesExcluded());
        config.setSmallTicketMax(dto.getSmallTicketMax());
        config.setMediumTicketMax(dto.getMediumTicketMax());
        config.setLargeTicketMax(dto.getLargeTicketMax());
        config.setJplus1Enabled(dto.getJplus1Enabled());

        // ===== MISES À JOUR CLAUDE ICI =====
        config.setJplus1Days(dto.getJplus1Days() != null ? dto.getJplus1Days() : 1);
        config.setWeekendForwardEnabled(dto.getWeekendForwardEnabled() != null
                ? dto.getWeekendForwardEnabled() : true);

        config.setUpdatedAt(LocalDateTime.now());
        config.setUpdatedBy("supervisor");

        SamplingConfig saved = samplingConfigRepository.save(config);
        log.info("✅ Config mise à jour: taux={}%, J+1={}, J+1_Days={}, WeekendForward={}",
                saved.getSamplingRate() * 100, saved.getJplus1Enabled(), saved.getJplus1Days(), saved.getWeekendForwardEnabled());
        return toDto(saved);
    }

    private SamplingConfig createDefaultConfig() {
        SamplingConfig config = SamplingConfig.builder()
                .samplingRate(0.01)
                .minSampleSize(1)
                .maxLinesExcluded(100)
                .smallTicketMax(20)
                .mediumTicketMax(40)
                .largeTicketMax(100)
                .jplus1Enabled(true)
                // ===== VALEURS PAR DÉFAUT AJOUTÉES ICI =====
                .jplus1Days(1)
                .weekendForwardEnabled(true)
                .updatedAt(LocalDateTime.now())
                .updatedBy("system")
                .build();
        return samplingConfigRepository.save(config);
    }

    private SamplingConfigDto toDto(SamplingConfig c) {
        return SamplingConfigDto.builder()
                .id(c.getId())
                .samplingRate(c.getSamplingRate())
                .minSampleSize(c.getMinSampleSize())
                .maxLinesExcluded(c.getMaxLinesExcluded())
                .smallTicketMax(c.getSmallTicketMax())
                .mediumTicketMax(c.getMediumTicketMax())
                .largeTicketMax(c.getLargeTicketMax())
                .jplus1Enabled(c.getJplus1Enabled())
                // ===== MISES À JOUR CLAUDE ICI =====
                .jplus1Days(c.getJplus1Days() != null ? c.getJplus1Days() : 1)
                .weekendForwardEnabled(c.getWeekendForwardEnabled() != null
                        ? c.getWeekendForwardEnabled() : true)
                .updatedAt(c.getUpdatedAt() != null ? c.getUpdatedAt().toString() : null)
                .updatedBy(c.getUpdatedBy())
                .build();
    }

    // ==========================================
    // HOLIDAYS
    // ==========================================
    public List<HolidayDto> getAllHolidays() {
        return holidayRepository.findAllByOrderByHolidayDateAsc()
                .stream().map(this::toDto).toList();
    }

    public List<HolidayDto> getHolidaysByYear(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return holidayRepository
                .findByHolidayDateBetweenOrderByHolidayDateAsc(start, end)
                .stream().map(this::toDto).toList();
    }

    @Transactional("moderationTransactionManager")
    public HolidayDto addHoliday(HolidayDto dto) {
        if (holidayRepository.existsByHolidayDate(dto.getHolidayDate())) {
            throw new RuntimeException("Jour férié déjà existant: " + dto.getHolidayDate());
        }
        Holiday holiday = Holiday.builder()
                .holidayDate(dto.getHolidayDate())
                .label(dto.getLabel())
                .action(dto.getAction() != null ? dto.getAction() : "SKIP")
                .alertLevel(dto.getAlertLevel() != null ? dto.getAlertLevel() : "INFO")
                .build();
        return toDto(holidayRepository.save(holiday));
    }

    @Transactional("moderationTransactionManager")
    public HolidayDto updateHoliday(Long id, HolidayDto dto) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jour férié non trouvé: " + id));
        holiday.setLabel(dto.getLabel());
        holiday.setAction(dto.getAction());
        holiday.setAlertLevel(dto.getAlertLevel());
        return toDto(holidayRepository.save(holiday));
    }

    @Transactional("moderationTransactionManager")
    public void deleteHoliday(Long id) {
        holidayRepository.deleteById(id);
        log.info("✅ Jour férié supprimé: {}", id);
    }

    public boolean isHoliday(LocalDate date) {
        return holidayRepository.existsByHolidayDate(date);
    }

    private HolidayDto toDto(Holiday h) {
        return HolidayDto.builder()
                .id(h.getId())
                .holidayDate(h.getHolidayDate())
                .label(h.getLabel())
                .action(h.getAction())
                .alertLevel(h.getAlertLevel())
                .build();
    }
}