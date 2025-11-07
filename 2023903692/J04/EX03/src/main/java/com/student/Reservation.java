package com.student;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Reservation {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String reservationId;
    private final Room room;
    private final User user;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int numberOfAttendees;

    public Reservation(String reservationId,
                       Room room,
                       User user,
                       LocalDateTime startTime,
                       LocalDateTime endTime,
                       int numberOfAttendees) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Reservation ID cannot be null or empty.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null.");
        }
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start and end time cannot be null.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Reservation start time cannot be in the past.");
        }
        if (numberOfAttendees <= 0) {
            throw new IllegalArgumentException("Number of attendees must be greater than zero.");
        }
        if (!room.canAccommodate(numberOfAttendees)) {
            throw new IllegalArgumentException("Room capacity is insufficient for attendees.");
        }

        this.reservationId = reservationId.trim();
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
        System.out.println("Room: " + room.getName() + " (" + room.getRoomId() + ")");
        System.out.println("User: " + user.getName() + " (" + user.getUserId() + ")");
        System.out.println("Email: " + user.getEmail());
        System.out.println("Attendees: " + numberOfAttendees);
        System.out.println("Start: " + FORMATTER.format(startTime));
        System.out.println("End: " + FORMATTER.format(endTime));
        System.out.printf("Duration: %.2f hours%n", getDuration());
    }

    public boolean hasConflict(Reservation other) {
        if (other == null) {
            return false;
        }
        boolean sameRoom = room.getRoomId().equalsIgnoreCase(other.getRoom().getRoomId());
        boolean overlap = startTime.isBefore(other.getEndTime()) && other.getStartTime().isBefore(endTime);
        return sameRoom && overlap;
    }

    public double getDuration() {
        long minutes = Duration.between(startTime, endTime).toMinutes();
        return minutes / 60.0;
    }
}

