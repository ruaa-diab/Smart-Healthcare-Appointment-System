package com.example.healthcaresystem.Doctor;


import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data
public class DoctorAvailabilityRequest {
    private List<WeekDays> days;     // e.g., SUNDAY to THURSDAY
    private LocalTime startTime;      // e.g., 09:00
    private LocalTime endTime;        // e.g., 17:00
    private int intervalMinutes = 30; // default 30 min interval
}
