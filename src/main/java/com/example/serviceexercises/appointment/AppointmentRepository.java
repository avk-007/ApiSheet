package com.example.serviceexercises.appointment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("select case when count(a)>0 then true else false end from Appointment a where a.doctorId = :doctorId and (:start < a.endTime and :end > a.startTime)")
    boolean existsConflict(@Param("doctorId") Long doctorId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
