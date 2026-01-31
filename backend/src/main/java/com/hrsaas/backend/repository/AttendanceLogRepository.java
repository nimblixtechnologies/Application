package com.hrsaas.backend.repository;

import com.hrsaas.backend.model.AttendanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, UUID> {
    List<AttendanceLog> findByUser_IdAndPunchTimeBetween(UUID userId, OffsetDateTime start, OffsetDateTime end);
    AttendanceLog findTopByUser_IdOrderByPunchTimeDesc(UUID userId);
}
