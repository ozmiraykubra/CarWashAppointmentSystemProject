package com.carwash.api.service.impl;

import com.carwash.api.entity.Appointment;
import com.carwash.api.entity.BusinessSetting;
import com.carwash.api.exception.BusinessException;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.TreeMap;

record BookingSchedule(LocalTime open, LocalTime close, int capacity) {
    BookingSchedule {
        if (!open.isBefore(close) || open.getSecond() != 0 || close.getSecond() != 0
                || open.getNano() != 0 || close.getNano() != 0 || capacity < 1) {
            throw new BusinessException("Açılış kapanıştan önce olmalı ve kapasite en az 1 olmalıdır.");
        }
    }

    static BookingSchedule from(List<BusinessSetting> settings) {
        LocalTime open = LocalTime.of(8, 0);
        LocalTime close = LocalTime.of(20, 0);
        int capacity = 2;
        try {
            for (BusinessSetting setting : settings) {
                String value = setting.getSettingValue() == null ? "" : setting.getSettingValue();
                switch (setting.getSettingKey()) {
                    case "businessOpenTime" -> open = LocalTime.parse(value);
                    case "businessCloseTime" -> close = LocalTime.parse(value);
                    case "concurrentSlots" -> capacity = Integer.parseInt(value);
                }
            }
        } catch (NumberFormatException | DateTimeParseException ex) {
            throw new BusinessException("Çalışma saatlerini ve kapasiteyi kontrol edin.");
        }
        return new BookingSchedule(open, close, capacity);
    }

    boolean validStart(LocalTime time, int interval) {
        return !time.isBefore(open) && time.isBefore(close) && time.getNano() == 0
                && (time.toSecondOfDay() - open.toSecondOfDay()) % (interval * 60) == 0;
    }

    boolean fits(LocalTime time, int minutes, List<Appointment> bookings) {
        int start = time.toSecondOfDay();
        long end = start + minutes * 60L;
        if (minutes <= 0 || time.isBefore(open) || end > close.toSecondOfDay()) return false;

        // Count simultaneous washes throughout [start, end), including off-grid reservations.
        var changes = new TreeMap<Integer, Integer>();
        for (Appointment booking : bookings) {
            int otherStart = booking.getAppointmentTime().toSecondOfDay();
            int otherEnd = otherStart + booking.bookedMinutes() * 60;
            if (otherStart >= end || otherEnd <= start) continue;
            changes.merge(Math.max(start, otherStart), 1, Integer::sum);
            changes.merge(otherEnd, -1, Integer::sum);
        }
        int occupied = 0;
        for (int delta : changes.values()) {
            occupied += delta;
            if (occupied >= capacity) return false;
        }
        return true;
    }
}
