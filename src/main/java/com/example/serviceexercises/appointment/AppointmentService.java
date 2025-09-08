package com.example.serviceexercises.appointment;

import com.example.serviceexercises.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service layer for managing hospital/doctor appointments.
 * <p>
 * Responsibilities:
 * - Business validations (time window, conflict rules).
 * - Orchestration between repository and business rules.
 * - Transaction management for safe booking.
 */
@Service
public class AppointmentService {

    // Repository for persistence operations on Appointment entity
    private final AppointmentRepository repo;

    // Constructor injection ensures repo is provided by Spring at runtime
    public AppointmentService(AppointmentRepository repo) {
        this.repo = repo;
    }

    /**
     * Books a new appointment if all business rules are satisfied.
     *
     * @param request Appointment entity containing doctor, patient, time info
     * @return Persisted Appointment (with DB-generated ID, timestamps, etc.)
     * <p>
     * Business Rules:
     * 1. Appointment must be between 9 AM and 6 PM.
     * 2. Doctor cannot have overlapping/conflicting appointments.
     * 3. If validations pass, appointment is saved in DB.
     * <p>
     * Transactional Notes:
     * - @Transactional ensures all DB operations inside this method
     * are executed atomically (commit/rollback together).
     */
    @Transactional
    public Appointment bookAppointment(Appointment request) {

        // Extract start and end time from incoming request
        LocalDateTime start = request.getStartTime();
        LocalDateTime end = request.getEndTime();

        // Business rule #1: Allowed working hours 9 AM – 6 PM only
        if (start.getHour() < 9 || end.getHour() > 18) {
            throw new BusinessException("Appointments allowed only between 9 AM and 6 PM");
        }

        // Business rule #2: Check for conflicts with existing appointments for the same doctor
        boolean conflict = repo.existsConflict(request.getDoctorId(), start, end);
        if (conflict) {
            throw new BusinessException("Slot unavailable");
        }

        // If all checks pass, save appointment in DB and return persisted entity
        return repo.save(request);
    }
}
