package com.carwash.api.service;

import com.carwash.api.enums.AppointmentStatus;
import com.carwash.api.repository.AppointmentRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.repository.WashServiceRepository;
import com.carwash.api.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {
    @Mock private AppointmentRepository appointments;
    @Mock private UserRepository users;
    @Mock private WashServiceRepository services;
    @InjectMocks private DashboardServiceImpl dashboard;

    @Test
    void dailyStatusCountsAreIndependent() {
        when(appointments.countByAppointmentDateAndStatus(any(LocalDate.class), eq(AppointmentStatus.PENDING)))
                .thenReturn(2);
        when(appointments.countByAppointmentDateAndStatus(any(LocalDate.class), eq(AppointmentStatus.APPROVED)))
                .thenReturn(3);
        when(appointments.countByAppointmentDateAndStatus(any(LocalDate.class), eq(AppointmentStatus.COMPLETED)))
                .thenReturn(4);
        when(appointments.countByAppointmentDateAndStatus(any(LocalDate.class), eq(AppointmentStatus.CANCELLED)))
                .thenReturn(1);

        var stats = dashboard.getDashboardStats();

        assertEquals(2, stats.getPendingAppointmentsToday());
        assertEquals(3, stats.getApprovedAppointmentsToday());
        assertEquals(4, stats.getCompletedAppointmentsToday());
        assertEquals(1, stats.getCancelledAppointmentsToday());
    }
}
