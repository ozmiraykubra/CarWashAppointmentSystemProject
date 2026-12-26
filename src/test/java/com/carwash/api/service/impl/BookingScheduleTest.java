package com.carwash.api.service.impl;

import com.carwash.api.entity.Appointment;
import com.carwash.api.entity.BusinessSetting;
import com.carwash.api.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingScheduleTest {
    private final BookingSchedule schedule = new BookingSchedule(LocalTime.of(8, 15), LocalTime.of(18, 0), 2);

    @Test
    void startsFollowOpeningMinutesAndRespectClosingTime() {
        assertTrue(schedule.validStart(LocalTime.of(8, 45), 30));
        assertFalse(schedule.validStart(LocalTime.of(8, 30), 30));
        assertFalse(schedule.validStart(LocalTime.of(8, 45, 1), 30));
        assertTrue(schedule.fits(LocalTime.of(17, 15), 45, List.of()));
        assertFalse(schedule.fits(LocalTime.of(17, 15), 46, List.of()));
    }

    @Test
    void checksTheWholeServiceWithoutDoubleCountingAdjacentBookings() {
        var start = LocalTime.of(9, 15);
        var first = booking("09:00", 45);
        var second = booking("09:45", 30);
        assertTrue(schedule.fits(start, 60, List.of(first, second)));
        assertFalse(schedule.fits(start, 60, List.of(first, second, booking("10:00", 20))));
        assertTrue(schedule.fits(start, 45, List.of(first, second, booking("10:00", 20))));
    }

    @ParameterizedTest
    @CsvSource({"concurrentSlots,0", "concurrentSlots,abc", "businessOpenTime,21:00",
            "businessCloseTime,08:00", "businessCloseTime,25:00", "businessOpenTime,09:00:01"})
    void rejectsInvalidScheduleChanges(String key, String value) {
        var setting = BusinessSetting.builder().settingKey(key).settingValue(value).build();
        assertThrows(BusinessException.class, () -> BookingSchedule.from(List.of(setting)));
    }

    private Appointment booking(String time, int minutes) {
        return Appointment.builder().appointmentTime(LocalTime.parse(time)).durationMinutes(minutes).build();
    }
}
