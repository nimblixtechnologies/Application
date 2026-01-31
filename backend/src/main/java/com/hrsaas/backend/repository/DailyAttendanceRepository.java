package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.DailyAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyAttendanceRepository extends JpaRepository<DailyAttendance, UUID> {
    Optional<DailyAttendance> findByUser_IdAndDate(UUID userId, LocalDate date);
    List<DailyAttendance> findByUser_IdAndDateBetween(UUID userId, LocalDate start, LocalDate end);
}
