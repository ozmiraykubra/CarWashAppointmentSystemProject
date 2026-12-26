package com.carwash.api.service.impl;

import com.carwash.api.dto.request.closeddate.ClosedDateRequest;
import com.carwash.api.dto.response.ClosedDateResponse;
import com.carwash.api.entity.ClosedDate;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.repository.ClosedDateRepository;
import com.carwash.api.service.AdminClosedDateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminClosedDateServiceImpl implements AdminClosedDateService {
    private final com.carwash.api.repository.BusinessSettingRepository settings;
    private final ClosedDateRepository closedDateRepository;

    @Override
    @Transactional
    public ClosedDateResponse addClosedDate(ClosedDateRequest request) {
        settings.lockSchedule();
        if (closedDateRepository.existsByClosedDate(request.getClosedDate())) {
            throw new BusinessException("Bu tarih zaten kapalı olarak işaretlenmiş: " + request.getClosedDate());
        }
        ClosedDate closedDate = ClosedDate.builder().closedDate(request.getClosedDate())
                .reason(request.getReason()).build();
        ClosedDate saved = closedDateRepository.save(closedDate);
        log.info("Kapalı gün eklendi: {} - {}", saved.getClosedDate(), saved.getReason());
        return ClosedDateResponse.from(saved);
    }

    @Override
    @Transactional
    public void removeClosedDate(LocalDate date) {
        ClosedDate closedDate = closedDateRepository.findByClosedDate(date)
                .orElseThrow(() -> new ResourceNotFoundException("Kapalı gün bulunamadı: " + date));
        closedDateRepository.delete(closedDate);
        log.info("Kapalı gün kaldırıldı: {}", date);
    }
}
