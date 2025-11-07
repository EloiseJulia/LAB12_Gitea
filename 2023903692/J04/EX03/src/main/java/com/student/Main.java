package com.student;

import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ReservationSystem system = new ReservationSystem("Company HQ");

        Room room1 = new Room("A101", "Small Meeting Room", 4, false);
        Room room2 = new Room("A102", "Conference Room", 12, true);
        Room room3 = new Room("B201", "Board Room", 20, true);

        system.addRoom(room1);
        system.addRoom(room2);
        system.addRoom(room3);

        System.out.println();
        system.displayAllRooms();

        User user1 = new User("U001", "Alice Johnson", "alice@company.com", "Engineering");
        User user2 = new User("U002", "Bob Smith", "bob@company.com", "Marketing");

        system.addUser(user1);
        system.addUser(user2);

        System.out.println();
        system.displayAllUsers();

        LocalDateTime tomorrow2pm = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow4pm = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow3pm = LocalDateTime.now().plusDays(1).withHour(15).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrow5pm = LocalDateTime.now().plusDays(1).withHour(17).withMinute(0).withSecond(0).withNano(0);

        Reservation res1 = new Reservation("R001", room1, user1, tomorrow2pm, tomorrow4pm, 3);
        system.makeReservation(res1);

        Reservation res2 = new Reservation("R002", room1, user2, tomorrow3pm, tomorrow5pm, 2);
        system.makeReservation(res2);

        Reservation res3 = new Reservation("R003", room2, user2, tomorrow3pm, tomorrow5pm, 8);
        system.makeReservation(res3);

        System.out.println("\n=== All Reservations ===");
        system.displayAllReservations();

        System.out.println("=== Upcoming Reservations ===");
        system.displayUpcomingReservations();

        System.out.println("=== Available Rooms Tomorrow 2-4pm (5 attendees) ===");
        List<Room> availableRooms = system.findAvailableRooms(tomorrow2pm, tomorrow4pm, 5);
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for that time.");
        } else {
            for (Room room : availableRooms) {
                System.out.println(room.getName());
            }
        }

        System.out.println("\n=== Reservations for User U001 ===");
        for (Reservation reservation : system.findReservationsByUser("U001")) {
            System.out.println(reservation.getReservationId());
        }

        System.out.println("\n=== Cancelling Reservation R003 ===");
        system.cancelReservation("R003");
        System.out.println("Total reservations: " + system.getTotalReservations());
    }
}

