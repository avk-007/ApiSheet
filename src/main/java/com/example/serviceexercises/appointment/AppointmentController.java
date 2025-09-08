package com.example.serviceexercises.appointment;

import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Appointment>> book(@RequestBody Appointment req) {
        return ResponseEntity.ok(ApiResponse.ok(service.bookAppointment(req)));
    }
}
