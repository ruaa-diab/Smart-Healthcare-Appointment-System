package com.example.healthcaresystem.Appointment;

// Thrown when a doctor's time slot is already booked, including when two
// requests race for the same slot and the database constraint rejects the second.
public class SlotAlreadyTakenException extends IllegalStateException {
    public SlotAlreadyTakenException(String message) {
        super(message);
    }
}
