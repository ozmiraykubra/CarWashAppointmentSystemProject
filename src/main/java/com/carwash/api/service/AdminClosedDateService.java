package com.carwash.api.service;

import com.carwash.api.dto.request.closeddate.ClosedDateRequest;
import com.carwash.api.dto.response.ClosedDateResponse;

import java.time.LocalDate;

public interface AdminClosedDateService {
    ClosedDateResponse addClosedDate(ClosedDateRequest request);
    void removeClosedDate(LocalDate date);
}
