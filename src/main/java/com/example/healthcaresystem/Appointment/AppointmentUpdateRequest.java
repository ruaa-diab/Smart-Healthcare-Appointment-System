package com.example.healthcaresystem.Appointment;
// Create this new class: AppointmentUpdateRequest.java

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentUpdateRequest {
    private Boolean completed;
    private LocalDate newDate;
    private LocalTime newTime;

    public AppointmentUpdateRequest() {}

    public AppointmentUpdateRequest(Boolean completed, LocalDate newDate, LocalTime newTime) {
        this.completed = completed;
        this.newDate = newDate;
        this.newTime = newTime;
    }
}