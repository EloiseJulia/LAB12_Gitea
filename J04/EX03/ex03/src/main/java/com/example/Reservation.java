package com.example;

import java.time.LocalDateTime;
import java.time.Duration;

public class Reservation {
    private String reservationId;
    private Room room;
    private User user;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int numberOfAttendees;

    public Reservation(String reservationId, Room room, User user, LocalDateTime startTime,
            LocalDateTime endTime, int numberOfAttendees) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Reservation ID cannot be null or empty");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start and end times cannot be null");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time cannot be in the past");
        }
        if (numberOfAttendees <= 0) {
            throw new IllegalArgumentException("Number of attendees must be greater than 0");
        }
        if (!room.canAccommodate(numberOfAttendees)) {
            throw new IllegalArgumentException("Number of attendees exceeds room capacity");
        }

        this.reservationId = reservationId;
        this.room = room;
        this.user = user;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfAttendees = numberOfAttendees;
    }

    public String getReservationId() {
        return reservationId;
    }

    public Room getRoom() {
        return room;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getNumberOfAttendees() {
        return numberOfAttendees;
    }

    public void displayInfo() {
        System.out.println("Reservation ID: " + reservationId);
        System.out.println("--- Room Information ---");
        room.displayInfo();
        System.out.println("--- User Information ---");
        user.displayInfo();
        System.out.println("--- Reservation Details ---");
        System.out.println("Start Time: " + startTime);
        System.out.println("End Time: " + endTime);
        System.out.println("Number of Attendees: " + numberOfAttendees);
        System.out.println("Duration: " + getDuration() + " hours");
    }

    public boolean hasConflict(Reservation other) {
        return this.room.getRoomId().equals(other.room.getRoomId()) &&
                this.startTime.isBefore(other.endTime) &&
                other.startTime.isBefore(this.endTime);
    }

    public double getDuration() {
        Duration duration = Duration.between(startTime, endTime);
        return duration.toMinutes() / 60.0;
    }
}