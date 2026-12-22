package com.carwash.api.service.impl;

import com.carwash.api.entity.Appointment;
import com.carwash.api.entity.User;
import com.carwash.api.service.EmailService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.version1.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpEmailService implements EmailService {
    @Override public void sendVehicleReadyEmail(User user, Appointment appointment) {}
    @Override public void sendAppointmentConfirmedEmail(User user, Appointment appointment) {}
    @Override public void sendAppointmentRejectedEmail(User user, Appointment appointment, String reason) {}
    @Override public void sendAppointmentCreatedEmail(User user, Appointment appointment) {}
    @Override public void sendAppointmentCancelledEmail(User user, Appointment appointment) {}
    @Override public void sendAppointmentRescheduledEmail(User user, Appointment appointment) {}
    @Override public void sendAdminNewAppointmentEmail(User customer, Appointment appointment) {}
    @Override public void sendPasswordResetEmail(User user, String resetLink) {}
}
