package com.carwash.api.service.impl;

import com.carwash.api.dto.request.appointment.CreateAppointmentRequest;
import com.carwash.api.dto.request.appointment.RescheduleAppointmentRequest;
import com.carwash.api.dto.request.appointment.UpdateAppointmentStatusRequest;
import com.carwash.api.dto.response.AppointmentResponse;
import com.carwash.api.dto.response.TimeSlotResponse;
import com.carwash.api.entity.*;
import com.carwash.api.enums.AppointmentStatus;
import com.carwash.api.enums.DeliveryMethod;
import com.carwash.api.exception.BusinessException;
import com.carwash.api.exception.ResourceNotFoundException;
import com.carwash.api.exception.UnauthorizedException;
import com.carwash.api.repository.*;
import com.carwash.api.service.AppointmentService;
import com.carwash.api.service.Version1AppointmentService;
import com.carwash.api.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService, Version1AppointmentService {

    private final BusinessSettingRepository settings;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final WashServiceRepository washServiceRepository;
    private final VehicleRepository vehicleRepository;
    private final AddressRepository addressRepository;
    private final ClosedDateRepository closedDateRepository;
    private final EmailService emailService;
    private final com.carwash.api.repository.CompanyServicePriceRepository companyPriceRepository;

    @Value("${app.version1.enabled:false}")
    private boolean version1Enabled;

    @Value("${app.appointment.slot.start-hour:9}")
    private int slotStartHour;

    @Value("${app.appointment.slot.end-hour:19}")
    private int slotEndHour;

    @Value("${app.appointment.slot.duration-minutes:30}")
    private int slotDurationMinutes;

    @Value("${app.appointment.slot.capacity:2}")
    private int slotCapacity;

    private static final List<AppointmentStatus> EXCLUDED_STATUSES =
            List.of(AppointmentStatus.CANCELLED, AppointmentStatus.REJECTED);

    // ── Müşteri: kendi randevuları (sayfalı) ──────────────────────
    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getMyAppointmentsPaged(String email, Pageable pageable) {
        User user = getUser(email);
        return appointmentRepository.findAllByUserId(user.getId(), pageable)
                .map(AppointmentResponse::from);
    }

    // ── Müşteri: kendi randevuları (liste - geriye dönük uyumluluk) ─
    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String email) {
        User user = getUser(email);
        return appointmentRepository.findAllByUserId(user.getId())
                .stream()
                .sorted((a1, a2) -> {
                    int dateComp = a2.getAppointmentDate().compareTo(a1.getAppointmentDate());
                    if (dateComp != 0) return dateComp;
                    return a2.getAppointmentTime().compareTo(a1.getAppointmentTime());
                })
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getMyAppointmentById(String email, Long appointmentId) {
        User user = getUser(email);
        Appointment appointment = appointmentRepository.findByIdAndUserId(appointmentId, user.getId())
                .orElseThrow(() -> new UnauthorizedException("Bu randevuya erişim yetkiniz yok."));
        return AppointmentResponse.from(appointment);
    }

    // ── Admin: tüm randevular (sayfalı, ay filtreli) ───────────────────────
    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAllAppointmentsPaged(AppointmentStatus status, String yearMonth, String search, Pageable pageable) {
        LocalDate yearStart = null;
        LocalDate yearEnd = null;
        if (yearMonth != null && !yearMonth.isBlank()) {
            try {
                String[] parts = yearMonth.split("-");
                int year = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[1]);
                yearStart = LocalDate.of(year, month, 1);
                yearEnd = yearStart.withDayOfMonth(yearStart.lengthOfMonth());
            } catch (Exception ignored) {
                // invalid format, ignore month filter
            }
        }
        
        LocalDate finalYearStart = yearStart != null ? yearStart : LocalDate.of(1970, 1, 1);
        LocalDate finalYearEnd = yearEnd != null ? yearEnd : LocalDate.of(2100, 12, 31);
        
        String searchFilter = (search != null && !search.isBlank()) ? "%" + search.trim() + "%" : "";
        
        return appointmentRepository.findAllFiltered(status, finalYearStart, finalYearEnd, searchFilter, pageable)
                .map(AppointmentResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(Long id) {
        return AppointmentResponse.from(appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Randevu bulunamadı: " + id)));
    }

    // ── Randevu Oluştur ───────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponse createAppointment(String email, CreateAppointmentRequest request) {
        User user = getUser(email);
        log.info("Randevu oluşturuluyor - kullanıcı: {}, tarih: {}, saat: {}",
                email, request.getAppointmentDate(), request.getAppointmentTime());

        WashService washService = washServiceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Hizmet bulunamadı: " + request.getServiceId()));
        if (!washService.isActive()) throw new BusinessException("Seçilen hizmet aktif değil.");

        validateBooking(request.getAppointmentDate(), request.getAppointmentTime(),
                washService.getDurationMinutes(), null);

        Vehicle vehicle = vehicleRepository.findByIdAndUserId(request.getVehicleId(), user.getId())
                .orElseThrow(() -> new UnauthorizedException("Bu araca erişim yetkiniz yok."));

        // Aynı araç aynı gün çakışma kontrolü
        checkVehicleConflict(vehicle.getId(), request.getAppointmentDate(), null);

        Address pickupAddress = null;
        if (request.getDeliveryMethod() == DeliveryMethod.VALET) {
            if (request.getPickupAddressId() == null)
                throw new BusinessException("Vale seçeneği için adres bilgisi zorunludur.");
            pickupAddress = addressRepository.findByIdAndUserId(request.getPickupAddressId(), user.getId())
                    .orElseThrow(() -> new UnauthorizedException("Bu adrese erişim yetkiniz yok."));
        }

        boolean isCorporate = user.getUserType() == com.carwash.api.enums.UserType.CORPORATE;
        AppointmentStatus initialStatus = isCorporate ? AppointmentStatus.PENDING : AppointmentStatus.APPROVED;

        // Araç tipine göre özel fiyat varsa onu kullan, yoksa global fiyat
        java.math.BigDecimal finalPrice = washService.getPrice();
        if (washService.getVehiclePrices() != null && washService.getVehiclePrices().containsKey(vehicle.getVehicleType())) {
            finalPrice = washService.getVehiclePrices().get(vehicle.getVehicleType());
        }

        // Kurumsal kullanıcı için özel anlaşmalı fiyat varsa, her şeyi ezer
        if (version1Enabled && isCorporate) {
            finalPrice = companyPriceRepository
                    .findByUserIdAndWashServiceId(user.getId(), washService.getId())
                    .map(p -> p.getCustomPrice())
                    .orElse(finalPrice);
        }

        Appointment appointment = Appointment.builder()
                .user(user)
                .service(washService)
                .durationMinutes(washService.getDurationMinutes())
                .vehicle(vehicle)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .status(initialStatus)
                .deliveryMethod(request.getDeliveryMethod())
                .pickupAddress(pickupAddress)
                .totalPrice(finalPrice)
                .paymentRequired(!isCorporate)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Randevu oluşturuldu - ID: {}", saved.getId());

        if (initialStatus == AppointmentStatus.APPROVED) {
            emailService.sendAppointmentConfirmedEmail(user, saved);
        } else {
            emailService.sendAppointmentCreatedEmail(user, saved);
            // Kurumsal randevu → admin'e bildirim gönder
            emailService.sendAdminNewAppointmentEmail(user, saved);
        }

        return AppointmentResponse.from(saved);
    }

    // ── Randevu İptal ─────────────────────────────────────────────
    @Override
    @Transactional
    public void cancelAppointment(String email, Long appointmentId) {
        User user = getUser(email);
        Appointment appointment = appointmentRepository.findForUpdateByIdAndUserId(appointmentId, user.getId())
                .orElseThrow(() -> new UnauthorizedException("Bu randevuya erişim yetkiniz yok."));

        if (appointment.getStatus() != AppointmentStatus.PENDING &&
            appointment.getStatus() != AppointmentStatus.APPROVED) {
            throw new BusinessException("Sadece 'Onay Bekliyor' veya 'Onaylandı' durumundaki randevular iptal edilebilir.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setAdminNote("Müşteri tarafından iptal edildi.");
        appointmentRepository.save(appointment);

        emailService.sendAppointmentCancelledEmail(user, appointment);
        log.info("Randevu iptal edildi - ID: {}, kullanıcı: {}", appointmentId, email);
    }

    // ── Ödeme Onayla ───────────────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponse markAsPaid(String email, Long appointmentId) {
        User user = getUser(email);
        Appointment appointment = appointmentRepository.findForUpdateByIdAndUserId(appointmentId, user.getId())
                .orElseThrow(() -> new UnauthorizedException("Bu randevuya erişim yetkiniz yok."));

        if (!appointment.isPaymentRequired()) {
            throw new com.carwash.api.exception.BusinessException("Bu randevu için ödeme gerekmiyor.");
        }
        if (appointment.isPaid()) {
            throw new com.carwash.api.exception.BusinessException("Bu randevu zaten ödenmiş.");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED ||
            appointment.getStatus() == AppointmentStatus.REJECTED) {
            throw new com.carwash.api.exception.BusinessException("İptal veya reddedilmiş randevu için ödeme yapılamaz.");
        }

        appointment.setIsPaid(true);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Ödeme kaydedildi - Randevu ID: {}, kullanıcı: {}", appointmentId, email);
        return AppointmentResponse.from(saved);
    }

    // ── Randevu Yeniden Planla ────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponse rescheduleAppointment(String email, Long appointmentId, RescheduleAppointmentRequest request) {
        User user = getUser(email);
        Appointment appointment = appointmentRepository.findForUpdateByIdAndUserId(appointmentId, user.getId())
                .orElseThrow(() -> new UnauthorizedException("Bu randevuya erişim yetkiniz yok."));

        if (appointment.getStatus() != AppointmentStatus.PENDING &&
            appointment.getStatus() != AppointmentStatus.APPROVED) {
            throw new BusinessException("Sadece 'Onay Bekliyor' veya 'Onaylandı' durumundaki randevular yeniden planlanabilir.");
        }

        validateBooking(request.getNewDate(), request.getNewTime(), appointment.bookedMinutes(), appointmentId);
        checkVehicleConflict(appointment.getVehicle().getId(), request.getNewDate(), appointmentId);

        boolean isCorporate = user.getUserType() == com.carwash.api.enums.UserType.CORPORATE;
        AppointmentStatus newStatus = isCorporate ? AppointmentStatus.PENDING : AppointmentStatus.APPROVED;

        appointment.setAppointmentDate(request.getNewDate());
        appointment.setAppointmentTime(request.getNewTime());
        appointment.setStatus(newStatus); 
        Appointment saved = appointmentRepository.save(appointment);

        if (newStatus == AppointmentStatus.APPROVED) {
            emailService.sendAppointmentConfirmedEmail(user, saved);
        } else {
            emailService.sendAppointmentRescheduledEmail(user, saved);
        }
        log.info("Randevu yeniden planlandı - ID: {}, yeni: {} {}", appointmentId, request.getNewDate(), request.getNewTime());

        return AppointmentResponse.from(saved);
    }

    // ── Admin: Durum Güncelle ─────────────────────────────────────
    @Override
    @Transactional
    public AppointmentResponse updateStatus(Long appointmentId, UpdateAppointmentStatusRequest request) {
        Appointment appointment = appointmentRepository.findForUpdateById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Randevu bulunamadı: " + appointmentId));

        AppointmentStatus oldStatus = appointment.getStatus();
        if (!oldStatus.allowsAdminTransitionTo(request.getStatus())) {
            throw new BusinessException("Randevu mevcut durumundan seçilen duruma geçirilemez.");
        }
        appointment.setStatus(request.getStatus());
        if (request.getAdminNote() != null) appointment.setAdminNote(request.getAdminNote());

        // Kurumsal müşteriler ödeme yapmaz, COMPLETED olunca ciroya girer
        if (request.getStatus() == AppointmentStatus.COMPLETED && !appointment.isPaymentRequired()) {
            appointment.setIsPaid(true);
        }

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Randevu durumu güncellendi - ID: {}, {} → {}", appointmentId, oldStatus, request.getStatus());

        // Durum geçişlerine göre mail gönder
        User user = saved.getUser();
        switch (request.getStatus()) {
            case APPROVED ->   emailService.sendAppointmentConfirmedEmail(user, saved);
            case REJECTED ->   emailService.sendAppointmentRejectedEmail(user, saved, request.getAdminNote());
            case COMPLETED ->  emailService.sendVehicleReadyEmail(user, saved);
            default -> { /* PENDING, CANCELLED için mail yok */ }
        }

        return AppointmentResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeSlotResponse> getAvailableSlots(LocalDate date, Long serviceId) {
        LocalDateTime now = LocalDateTime.now();
        if (date.isBefore(now.toLocalDate()) || closedDateRepository.existsByClosedDate(date)) return List.of();
        int minutes = serviceId == null ? 1 : washServiceRepository.findById(serviceId)
                .filter(WashService::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Aktif hizmet bulunamadı."))
                .getDurationMinutes();
        var schedule = schedule(false);
        var bookings = activeBookings(date, null);
        var slots = new ArrayList<TimeSlotResponse>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        for (int minute = schedule.open().toSecondOfDay() / 60;
             minute < schedule.close().toSecondOfDay() / 60; minute += slotDurationMinutes) {
            var time = LocalTime.ofSecondOfDay(minute * 60L);
            slots.add(TimeSlotResponse.builder().time(time).label(time.format(formatter))
                    .available(date.atTime(time).isAfter(now) && schedule.fits(time, minutes, bookings)).build());
        }
        return slots;
    }

    private BookingSchedule schedule(boolean forUpdate) {
        var values = forUpdate ? settings.lockSchedule() : settings.findAll();
        return version1Enabled ? BookingSchedule.from(values)
                : new BookingSchedule(LocalTime.of(slotStartHour, 0), LocalTime.of(slotEndHour, 0), slotCapacity);
    }

    private List<Appointment> activeBookings(LocalDate date, Long excludeId) {
        return appointmentRepository.findAllByAppointmentDate(date).stream()
                .filter(a -> !EXCLUDED_STATUSES.contains(a.getStatus()))
                .filter(a -> excludeId == null || !excludeId.equals(a.getId())).toList();
    }

    private void validateBooking(LocalDate date, LocalTime time, int minutes, Long excludeId) {
        var schedule = schedule(true);
        if (!date.atTime(time).isAfter(LocalDateTime.now())) {
            throw new BusinessException("Geçmiş saate randevu oluşturulamaz.");
        }
        if (closedDateRepository.existsByClosedDate(date)) {
            throw new BusinessException("Seçilen tarihte işletme kapalı.");
        }
        if (!schedule.validStart(time, slotDurationMinutes)) {
            throw new BusinessException("Çalışma saatleri içinden geçerli bir başlangıç saati seçin.");
        }
        if (!schedule.fits(time, minutes, activeBookings(date, excludeId))) {
            throw new BusinessException("Hizmet süresi boyunca yeterli kapasite yok veya kapanış saati aşılıyor.");
        }
    }

    // ── Yardımcı: Aynı Araç Aynı Gün Çakışma ────────────────────
    private void checkVehicleConflict(Long vehicleId, LocalDate date, Long excludeAppointmentId) {
        List<Appointment> existing = appointmentRepository
                .findAllByVehicleIdAndAppointmentDateAndStatusNotIn(vehicleId, date, EXCLUDED_STATUSES);

        boolean conflict = existing.stream()
                .anyMatch(a -> excludeAppointmentId == null || !a.getId().equals(excludeAppointmentId));

        if (conflict) {
            throw new BusinessException("Bu araç için " + date + " tarihinde zaten bir randevu mevcut.");
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı."));
    }
}
