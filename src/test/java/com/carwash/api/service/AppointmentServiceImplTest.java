package com.carwash.api.service;

import com.carwash.api.dto.request.appointment.CreateAppointmentRequest;
import com.carwash.api.entity.Appointment;
import com.carwash.api.entity.User;
import com.carwash.api.entity.Vehicle;
import com.carwash.api.entity.WashService;
import com.carwash.api.enums.AppointmentStatus;
import com.carwash.api.enums.DeliveryMethod;
import com.carwash.api.enums.Role;
import com.carwash.api.enums.UserType;
import com.carwash.api.enums.VehicleType;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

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
        when(appointmentRepository.findByIdAndUserId(66L, customer.getId())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        appointmentService.cancelAppointment(customer.getEmail(), 66L);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
        verify(emailService).sendAppointmentCancelledEmail(customer, appointment);
    }
}
