package com.example;

import java.util.ArrayList;
import java.time.LocalDateTime;

public class ReservationSystem {
    private String systemName;
    private ArrayList<Room> rooms;
    private ArrayList<User> users;
    private ArrayList<Reservation> reservations;

    public ReservationSystem(String systemName) {
        this.systemName = systemName;
        this.rooms = new ArrayList<>();
        this.users = new ArrayList<>();
        this.reservations = new ArrayList<>();
    }

    public void addRoom(Room room) {
        if (room != null) {
            rooms.add(room);
        }
    }

    public Room findRoomById(String roomId) {
        for (Room room : rooms) {
            if (room.getRoomId().equals(roomId)) {
                return room;
            }
        }
        return null;
    }

    public void displayAllRooms() {
        System.out.println("\n=== All Rooms in " + systemName + " ===");
        for (Room room : rooms) {
            room.displayInfo();
            System.out.println("-------------------");
        }
    }

    public void addUser(User user) {
        if (user != null) {
            users.add(user);
        }
    }

    public User findUserById(String userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public void displayAllUsers() {
        System.out.println("\n=== All Users in " + systemName + " ===");
        for (User user : users) {
            user.displayInfo();
            System.out.println("-------------------");
        }
    }

    public boolean makeReservation(Reservation reservation) {
        if (reservation == null) {
            System.out.println("Error: Reservation cannot be null");
            return false;
        }

        for (Reservation existing : reservations) {
            if (reservation.hasConflict(existing)) {
                System.out.println("Error: Reservation " + reservation.getReservationId() +
                        " conflicts with existing reservation " + existing.getReservationId());
                return false;
            }
        }

        reservations.add(reservation);
        System.out.println("Reservation " + reservation.getReservationId() + " created successfully");
        return true;
    }

    public boolean cancelReservation(String reservationId) {
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getReservationId().equals(reservationId)) {
                reservations.remove(i);
                System.out.println("Reservation " + reservationId + " cancelled successfully");
                return true;
            }
        }
        System.out.println("Error: Reservation " + reservationId + " not found");
        return false;
    }

    public ArrayList<Reservation> findReservationsByUser(String userId) {
        ArrayList<Reservation> userReservations = new ArrayList<>();
        for (Reservation res : reservations) {
            if (res.getUser().getUserId().equals(userId)) {
                userReservations.add(res);
            }
        }
        return userReservations;
    }

    public ArrayList<Reservation> findReservationsByRoom(String roomId) {
        ArrayList<Reservation> roomReservations = new ArrayList<>();
        for (Reservation res : reservations) {
            if (res.getRoom().getRoomId().equals(roomId)) {
                roomReservations.add(res);
            }
        }
        return roomReservations;
    }

    public ArrayList<Room> findAvailableRooms(LocalDateTime start, LocalDateTime end, int attendees) {
        ArrayList<Room> availableRooms = new ArrayList<>();

        for (Room room : rooms) {
            if (!room.canAccommodate(attendees)) {
                continue;
            }

            boolean isAvailable = true;
            ArrayList<Reservation> roomReservations = findReservationsByRoom(room.getRoomId());

            for (Reservation res : roomReservations) {
                if (start.isBefore(res.getEndTime()) && res.getStartTime().isBefore(end)) {
                    isAvailable = false;
                    break;
                }
            }

            if (isAvailable) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    public void displayAllReservations() {
        System.out.println("\n=== All Reservations in " + systemName + " ===");
        if (reservations.isEmpty()) {
            System.out.println("No reservations found");
            return;
        }

        for (Reservation res : reservations) {
            res.displayInfo();
            System.out.println("====================================");
        }
    }

    public void displayUpcomingReservations() {
        System.out.println("\n=== Upcoming Reservations in " + systemName + " ===");
        LocalDateTime now = LocalDateTime.now();
        boolean hasUpcoming = false;

        for (Reservation res : reservations) {
            if (res.getStartTime().isAfter(now)) {
                res.displayInfo();
                System.out.println("====================================");
                hasUpcoming = true;
            }
        }

        if (!hasUpcoming) {
            System.out.println("No upcoming reservations");
        }
    }

    public int getTotalReservations() {
        return reservations.size();
    }
}
