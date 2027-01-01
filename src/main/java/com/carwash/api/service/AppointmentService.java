package com.carwash.api.service;

import com.carwash.api.dto.request.appointment.CreateAppointmentRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.dto.response.TimeSlotResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    List<AppointmentResponse> getMyAppointments(String email);
    Page<AppointmentResponse> getMyAppointmentsPaged(String email, Pageable pageable);
    AppointmentResponse getMyAppointmentById(String email, Long appointmentId);
    AppointmentResponse createAppointment(String email, CreateAppointmentRequest request);
    void cancelAppointment(String email, Long appointmentId);
    List<TimeSlotResponse> getAvailableSlots(LocalDate date, Long serviceId);
}
