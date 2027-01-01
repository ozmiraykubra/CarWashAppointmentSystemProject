package com.carwash.api.enums;

public enum AppointmentStatus {
    PENDING,    // Onay Bekliyor
    APPROVED,   // Onaylandı
    REJECTED,   // Reddedildi
    COMPLETED,  // Tamamlandı - Araç hazır
    CANCELLED;  // İptal Edildi (müşteri tarafından)

    public boolean allowsAdminTransitionTo(AppointmentStatus next) {
        return switch (this) {
            case PENDING -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == COMPLETED;
            case REJECTED, COMPLETED, CANCELLED -> false;
        };
    }
}
