package com.carwash.api.service;

import com.carwash.api.dto.request.appointment.RescheduleAppointmentRequest;
import com.carwash.api.dto.request.appointment.UpdateAppointmentStatusRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface Version1AppointmentService {
    Page<AppointmentResponse> getAllAppointmentsPaged(
            AppointmentStatus status, String yearMonth, String search, Pageable pageable);
    AppointmentResponse getAppointmentById(Long id);
    AppointmentResponse rescheduleAppointment(String email, Long appointmentId, RescheduleAppointmentRequest request);
    AppointmentResponse updateStatus(Long appointmentId, UpdateAppointmentStatusRequest request);
    AppointmentResponse markAsPaid(String email, Long appointmentId);
}
