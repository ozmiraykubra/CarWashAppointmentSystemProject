package com.carwash.api.service;

import com.carwash.api.dto.response.ClosedDateResponse;

import java.time.LocalDate;
import java.util.List;

public interface ClosedDateService {
    List<ClosedDateResponse> getUpcomingClosedDates();
    boolean isClosedDate(LocalDate date);
}
