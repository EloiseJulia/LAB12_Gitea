package com.student;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationSystem {
    private final String systemName;
    private final List<Room> rooms;
    private final List<User> users;
    private final List<Reservation> reservations;

    public ReservationSystem(String systemName) {
        if (systemName == null || systemName.trim().isEmpty()) {
            throw new IllegalArgumentException("System name cannot be null or empty.");
        }
        this.systemName = systemName.trim();
        this.rooms = new ArrayList<>();
        this.users = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    public String getSystemName() {
        return systemName;
    }

    public void addRoom(Room room) {
        if (room == null) {
            System.out.println("Error: Cannot add a null room.");
            return;
        }
        if (findRoomById(room.getRoomId()) != null) {
            System.out.println("Error: Room with ID " + room.getRoomId() + " already exists.");
            return;
        }
        rooms.add(room);
        System.out.println("Added room: " + room.getName());
    }

    public Room findRoomById(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            return null;
        }
        String target = roomId.trim();
        for (Room room : rooms) {
            if (room.getRoomId().equalsIgnoreCase(target)) {
                return room;
            }
        }
        return null;
    }

    public void displayAllRooms() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms registered yet.");
            return;
        }
        for (Room room : rooms) {
            room.displayInfo();
            System.out.println();
        }
    }

    public void addUser(User user) {
        if (user == null) {
            System.out.println("Error: Cannot add a null user.");
            return;
        }
        if (findUserById(user.getUserId()) != null) {
            System.out.println("Error: User with ID " + user.getUserId() + " already exists.");
            return;
        }
        users.add(user);
        System.out.println("Added user: " + user.getName());
    }

    public User findUserById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        String target = userId.trim();
        for (User user : users) {
            if (user.getUserId().equalsIgnoreCase(target)) {
                return user;
            }
        }
        return null;
    }

    public void displayAllUsers() {
        if (users.isEmpty()) {
            System.out.println("No users registered yet.");
            return;
        }
        for (User user : users) {
            user.displayInfo();
            System.out.println();
        }
    }

    public boolean makeReservation(Reservation reservation) {
        if (reservation == null) {
            System.out.println("Error: Reservation cannot be null.");
            return false;
        }
        if (!reservation.getRoom().canAccommodate(reservation.getNumberOfAttendees())) {
            System.out.println("Error: Room capacity is insufficient for this reservation.");
            return false;
        }
        for (Reservation existing : reservations) {
            if (existing.hasConflict(reservation)) {
                System.out.println("Error: Reservation conflicts with existing booking " + existing.getReservationId() + ".");
                return false;
            }
        }
        reservations.add(reservation);
        System.out.println("Reservation " + reservation.getReservationId() + " confirmed for room " + reservation.getRoom().getName() + ".");
        return true;
    }

    public boolean cancelReservation(String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            System.out.println("Error: Reservation ID cannot be null or empty.");
            return false;
        }
        String target = reservationId.trim();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getReservationId().equalsIgnoreCase(target)) {
                reservations.remove(i);
                System.out.println("Reservation " + target + " cancelled.");
                return true;
            }
        }
        System.out.println("Error: Reservation with ID " + target + " not found.");
        return false;
    }

    public List<Reservation> findReservationsByUser(String userId) {
        List<Reservation> results = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            return results;
        }
        String target = userId.trim();
        for (Reservation reservation : reservations) {
            if (reservation.getUser().getUserId().equalsIgnoreCase(target)) {
                results.add(reservation);
            }
        }
        return results;
    }

    public List<Reservation> findReservationsByRoom(String roomId) {
        List<Reservation> results = new ArrayList<>();
        if (roomId == null || roomId.trim().isEmpty()) {
            return results;
        }
        String target = roomId.trim();
        for (Reservation reservation : reservations) {
            if (reservation.getRoom().getRoomId().equalsIgnoreCase(target)) {
                results.add(reservation);
            }
        }
        return results;
    }

    public List<Room> findAvailableRooms(LocalDateTime start, LocalDateTime end, int attendees) {
        List<Room> availableRooms = new ArrayList<>();
        if (start == null || end == null || !start.isBefore(end)) {
            return availableRooms;
        }
        for (Room room : rooms) {
            if (!room.canAccommodate(attendees)) {
                continue;
            }
            if (isRoomFree(room, start, end)) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    private boolean isRoomFree(Room room, LocalDateTime start, LocalDateTime end) {
        for (Reservation reservation : reservations) {
            if (!reservation.getRoom().getRoomId().equalsIgnoreCase(room.getRoomId())) {
                continue;
            }
            boolean overlaps = start.isBefore(reservation.getEndTime()) && reservation.getStartTime().isBefore(end);
            if (overlaps) {
                return false;
            }
        }
        return true;
    }

    public void displayAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations created yet.");
            return;
        }
        for (Reservation reservation : reservations) {
            reservation.displayInfo();
            System.out.println();
        }
    }

    public void displayUpcomingReservations() {
        LocalDateTime now = LocalDateTime.now();
        boolean found = false;
        for (Reservation reservation : reservations) {
            if (reservation.getStartTime().isAfter(now)) {
                reservation.displayInfo();
                System.out.println();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No upcoming reservations.");
        }
    }

    public int getTotalReservations() {
        return reservations.size();
    }
}

