package com.carwash.api.repository;

import com.carwash.api.entity.BusinessSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessSettingRepository extends JpaRepository<BusinessSetting, Long> {
    Optional<BusinessSetting> findBySettingKey(String settingKey);
    // Lock in a stable order so competing writes see the latest schedule and bookings.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from BusinessSetting s order by s.id")
    List<BusinessSetting> lockSchedule();

    boolean existsBySettingKey(String settingKey);
}
