package com.carwash.api.service.impl;

import com.carwash.api.dto.response.ClosedDateResponse;
import com.carwash.api.repository.ClosedDateRepository;
import com.carwash.api.service.ClosedDateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClosedDateServiceImpl implements ClosedDateService {

    private final ClosedDateRepository closedDateRepository;

    @Override
    public List<ClosedDateResponse> getUpcomingClosedDates() {
        return closedDateRepository
                .findAllByClosedDateGreaterThanEqualOrderByClosedDateAsc(LocalDate.now())
                .stream().map(ClosedDateResponse::from).collect(Collectors.toList());
    }

    @Override
    public boolean isClosedDate(LocalDate date) {
        return closedDateRepository.existsByClosedDate(date);
    }
}
