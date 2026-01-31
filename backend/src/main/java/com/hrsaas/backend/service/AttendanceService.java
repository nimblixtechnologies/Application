package com.hrsaas.backend.service;

import com.hrsaas.backend.dto.ClockRequest;
import com.hrsaas.backend.dto.ManualAttendanceRequest;
import com.hrsaas.backend.exception.AppException;
import com.hrsaas.backend.model.AttendanceLog;
import com.hrsaas.backend.model.DailyAttendance;
import com.hrsaas.backend.model.User;
import com.hrsaas.backend.repository.AttendanceLogRepository;
import com.hrsaas.backend.repository.DailyAttendanceRepository;
import com.hrsaas.backend.repository.UserRepository;
import com.hrsaas.backend.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceLogRepository logRepository;
    private final DailyAttendanceRepository dailyRepository;
    private final UserRepository userRepository;

    @Transactional
    public AttendanceLog clockIn(User actor, ClockRequest req) {
        return doClock(actor, req, "CLOCK_IN");
    }

    @Transactional
    public AttendanceLog clockOut(User actor, ClockRequest req) {
        return doClock(actor, req, "CLOCK_OUT");
    }

    private AttendanceLog doClock(User actor, ClockRequest req, String type) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);

        AttendanceLog log = new AttendanceLog();
        log.setUser(actor);
        log.setPunchTime(OffsetDateTime.now());
        log.setType(type);
        if (req != null) {
            log.setLatitude(req.getLatitude());
            log.setLongitude(req.getLongitude());
            log.setDeviceId(req.getDeviceId());
            log.setSelfieUrl(req.getSelfieUrl());
        }
        log.setVerificationMethod("GPS");
        log.setIsVerified(Boolean.TRUE);
        logRepository.save(log);

        LocalDate day = log.getPunchTime().toLocalDate();
        DailyAttendance daily = dailyRepository.findByUser_IdAndDate(actor.getId(), day)
                .orElseGet(() -> {
                    DailyAttendance d = new DailyAttendance();
                    d.setUser(actor);
                    d.setDate(day);
                    d.setStatus("PRESENT");
                    return d;
                });

        if ("CLOCK_IN".equals(type)) {
            if (daily.getFirstIn() == null) {
                daily.setFirstIn(log.getPunchTime());
            }
        } else if ("CLOCK_OUT".equals(type)) {
            daily.setLastOut(log.getPunchTime());
        }

        if (daily.getFirstIn() != null && daily.getLastOut() != null) {
            Duration dur = Duration.between(daily.getFirstIn(), daily.getLastOut());
            BigDecimal hours = BigDecimal.valueOf(dur.toMinutes() / 60.0).setScale(2, BigDecimal.ROUND_HALF_UP);
            daily.setTotalHours(hours);
        }

        dailyRepository.save(daily);
        return log;
    }

    @Transactional
    public DailyAttendance manualEntry(ManualAttendanceRequest req) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) throw new AppException("Missing tenant", HttpStatus.UNAUTHORIZED);
        Optional<User> userOpt = userRepository.findById(req.getUserId());
        if (userOpt.isEmpty()) throw new AppException("User not found", HttpStatus.NOT_FOUND, "USER_NOT_FOUND");
        User user = userOpt.get();

        DailyAttendance daily = dailyRepository.findByUser_IdAndDate(user.getId(), req.getDate())
                .orElseGet(() -> {
                    DailyAttendance d = new DailyAttendance();
                    d.setUser(user);
                    d.setDate(req.getDate());
                    return d;
                });

        daily.setFirstIn(req.getFirstIn());
        daily.setLastOut(req.getLastOut());
        daily.setStatus(req.getStatus());
        if (req.getFirstIn() != null && req.getLastOut() != null) {
            Duration dur = Duration.between(req.getFirstIn(), req.getLastOut());
            BigDecimal hours = BigDecimal.valueOf(dur.toMinutes() / 60.0).setScale(2, BigDecimal.ROUND_HALF_UP);
            daily.setTotalHours(hours);
        }
        return dailyRepository.save(daily);
    }

    @Transactional(readOnly = true)
    public List<DailyAttendance> monthlySummary(UUID userId, int month, int year) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return dailyRepository.findByUser_IdAndDateBetween(userId, start, end);
    }
}
