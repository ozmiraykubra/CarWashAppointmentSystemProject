package com.carwash.api.service;

import com.carwash.api.dto.request.appointment.CreateAppointmentRequest;
import com.carwash.api.dto.request.appointment.UpdateAppointmentStatusRequest;
import com.carwash.api.entity.Appointment;
import com.carwash.api.entity.User;
import com.carwash.api.entity.Vehicle;
import com.carwash.api.entity.WashService;
import com.carwash.api.enums.AppointmentStatus;
import com.carwash.api.enums.DeliveryMethod;
import com.carwash.api.enums.Role;
import com.carwash.api.enums.UserType;
import com.carwash.api.enums.VehicleType;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.exception.UnauthorizedException;
import com.carwash.api.repository.AddressRepository;
import com.carwash.api.repository.AppointmentRepository;
import com.carwash.api.repository.ClosedDateRepository;
import com.carwash.api.repository.CompanyServicePriceRepository;
import com.carwash.api.repository.UserRepository;
import com.carwash.api.repository.VehicleRepository;
import com.carwash.api.repository.WashServiceRepository;
import com.carwash.api.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock private com.carwash.api.repository.BusinessSettingRepository settings;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private WashServiceRepository washServiceRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private ClosedDateRepository closedDateRepository;
    @Mock private EmailService emailService;
    @Mock private CompanyServicePriceRepository companyPriceRepository;
    @InjectMocks private AppointmentServiceImpl appointmentService;

    private User customer;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(appointmentService, "slotStartHour", 8);
        ReflectionTestUtils.setField(appointmentService, "slotEndHour", 20);
        ReflectionTestUtils.setField(appointmentService, "slotDurationMinutes", 30);
        ReflectionTestUtils.setField(appointmentService, "slotCapacity", 2);
        customer = User.builder()
                .id(7L).email("customer@example.com").firstName("Aylin").lastName("Test")
                .role(Role.CUSTOMER).userType(UserType.INDIVIDUAL).isActive(true).build();
    }

    @Test
    void customerCannotReadAnotherCustomersAppointment() {
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(appointmentRepository.findByIdAndUserId(55L, customer.getId())).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class,
                () -> appointmentService.getMyAppointmentById(customer.getEmail(), 55L));
    }

    @Test
    void customerCanBookAnAvailableSlotAndReceivesExistingResponseShape() {
        LocalDate date = LocalDate.now().plusDays(2);
        User customer = this.customer;
        WashService service = WashService.builder().id(3L).name("Basic wash")
                .price(new BigDecimal("120.00")).durationMinutes(30).isActive(true).build();
        Vehicle vehicle = Vehicle.builder().id(9L).user(customer).plateNumber("07 ABC 123")
                .brand("Test").model("Car").vehicleType(VehicleType.SEDAN).build();
        CreateAppointmentRequest request = new CreateAppointmentRequest();
        request.setServiceId(service.getId());
        request.setVehicleId(vehicle.getId());
        request.setAppointmentDate(date);
        request.setAppointmentTime(LocalTime.of(10, 0));
        request.setDeliveryMethod(DeliveryMethod.SELF_DROP);

        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(washServiceRepository.findById(service.getId())).thenReturn(Optional.of(service));
        when(closedDateRepository.existsByClosedDate(date)).thenReturn(false);
        when(appointmentRepository.findAllByAppointmentDate(date)).thenReturn(List.of());
        when(vehicleRepository.findByIdAndUserId(vehicle.getId(), customer.getId())).thenReturn(Optional.of(vehicle));
        when(appointmentRepository.findAllByVehicleIdAndAppointmentDateAndStatusNotIn(
                vehicle.getId(), date, List.of(AppointmentStatus.CANCELLED, AppointmentStatus.REJECTED)))
                .thenReturn(List.of());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment saved = invocation.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        var response = appointmentService.createAppointment(customer.getEmail(), request);

        assertEquals(101L, response.getId());
        assertEquals("07 ABC 123", response.getVehiclePlate());
        assertEquals(new BigDecimal("120.00"), response.getTotalPrice());
        assertEquals(AppointmentStatus.APPROVED, response.getStatus());
    }

    @Test
    void customerCanCancelTheirOwnPendingAppointment() {
        Appointment appointment = Appointment.builder().id(66L).user(customer)
                .status(AppointmentStatus.PENDING).build();
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(appointmentRepository.findForUpdateByIdAndUserId(66L, customer.getId())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        appointmentService.cancelAppointment(customer.getEmail(), 66L);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
        verify(emailService).sendAppointmentCancelledEmail(customer, appointment);
    }

    @ParameterizedTest
    @CsvSource({"PENDING,APPROVED", "PENDING,REJECTED", "APPROVED,COMPLETED"})
    void adminCanProcessAppointments(AppointmentStatus current, AppointmentStatus next) {
        Appointment appointment = appointmentWithStatus(current);
        when(appointmentRepository.findForUpdateById(66L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);
        var request = new UpdateAppointmentStatusRequest();
        request.setStatus(next);
        request.setAdminNote("Service note");

        var result = appointmentService.updateStatus(66L, request);

        assertEquals(next, result.getStatus());
        assertEquals("Service note", result.getAdminNote());
        switch (next) {
            case APPROVED -> verify(emailService).sendAppointmentConfirmedEmail(customer, appointment);
            case REJECTED -> verify(emailService).sendAppointmentRejectedEmail(customer, appointment, "Service note");
            case COMPLETED -> verify(emailService).sendVehicleReadyEmail(customer, appointment);
            default -> throw new AssertionError(next);
        }
    }

    @ParameterizedTest
    @CsvSource({"PENDING,COMPLETED", "APPROVED,REJECTED", "APPROVED,APPROVED",
            "COMPLETED,PENDING", "CANCELLED,APPROVED", "REJECTED,APPROVED", "PENDING,CANCELLED"})
    void invalidAdminChangesLeaveTheAppointmentUntouched(AppointmentStatus current, AppointmentStatus next) {
        Appointment appointment = appointmentWithStatus(current);
        appointment.setAdminNote("Original");
        when(appointmentRepository.findForUpdateById(66L)).thenReturn(Optional.of(appointment));
        var request = new UpdateAppointmentStatusRequest();
        request.setStatus(next);
        request.setAdminNote("Replacement");

        assertThrows(BusinessException.class, () -> appointmentService.updateStatus(66L, request));

        assertEquals(current, appointment.getStatus());
        assertEquals("Original", appointment.getAdminNote());
        verify(appointmentRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }

    private Appointment appointmentWithStatus(AppointmentStatus status) {
        return Appointment.builder().id(66L).user(customer).status(status)
                .vehicle(Vehicle.builder().id(9L).build())
                .service(WashService.builder().id(3L).build()).build();
    }

    @ParameterizedTest
    @CsvSource({"true,false,false", "true,true,true", "false,false,true"})
    void completionOnlyRecordsPaymentAutomaticallyForCorporateBookings(
            boolean paymentRequired, boolean alreadyPaid, boolean expectedPaid) {
        Appointment appointment = appointmentWithStatus(AppointmentStatus.APPROVED);
        if (!paymentRequired) customer.setUserType(UserType.CORPORATE);
        appointment.setPaymentRequired(paymentRequired);
        appointment.setIsPaid(alreadyPaid);
        when(appointmentRepository.findForUpdateById(66L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);
        var request = new UpdateAppointmentStatusRequest();
        request.setStatus(AppointmentStatus.COMPLETED);

        assertEquals(expectedPaid, appointmentService.updateStatus(66L, request).isPaid());
    }

    @Test
    void customerCanRecordDemoPaymentOnlyOnce() {
        Appointment appointment = appointmentWithStatus(AppointmentStatus.APPROVED);
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(appointmentRepository.findForUpdateByIdAndUserId(66L, customer.getId())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        assertTrue(appointmentService.markAsPaid(customer.getEmail(), 66L).isPaid());
        assertThrows(BusinessException.class, () -> appointmentService.markAsPaid(customer.getEmail(), 66L));
        verify(appointmentRepository).save(appointment);
    }

    @ParameterizedTest
    @CsvSource({"CANCELLED,true", "REJECTED,true", "APPROVED,false"})
    void ineligibleBookingsCannotBePaid(AppointmentStatus status, boolean paymentRequired) {
        Appointment appointment = appointmentWithStatus(status);
        appointment.setPaymentRequired(paymentRequired);
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(appointmentRepository.findForUpdateByIdAndUserId(66L, customer.getId())).thenReturn(Optional.of(appointment));

        assertThrows(BusinessException.class, () -> appointmentService.markAsPaid(customer.getEmail(), 66L));
        assertFalse(appointment.isPaid());
        verify(appointmentRepository, never()).save(any());
    }
}
