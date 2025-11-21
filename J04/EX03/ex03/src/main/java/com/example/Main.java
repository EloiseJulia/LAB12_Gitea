package com.example;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        // Initialize system
        ReservationSystem system = new ReservationSystem("Company HQ");

        // Create rooms
        Room room1 = new Room("A101", "Small Meeting Room", 4, false);
        Room room2 = new Room("A102", "Conference Room", 12, true);
        Room room3 = new Room("B201", "Board Room", 20, true);

        system.addRoom(room1);
        system.addRoom(room2);
        system.addRoom(room3);

        // Create users
        User user1 = new User("U001", "Alice Johnson", "alice@company.com", "Engineering");
        User user2 = new User("U002", "Bob Smith", "bob@company.com", "Marketing");

        system.addUser(user1);
        system.addUser(user2);

        // Create reservations
        LocalDateTime tomorrow2pm = LocalDateTime.now().plusDays(1).withHour(14).withMinute(0);
        LocalDateTime tomorrow4pm = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0);

        Reservation res1 = new Reservation("R001", room1, user1, tomorrow2pm, tomorrow4pm, 3);
        system.makeReservation(res1);

        // Test conflict - same room, overlapping time
        LocalDateTime tomorrow3pm = LocalDateTime.now().plusDays(1).withHour(15).withMinute(0);
        LocalDateTime tomorrow5pm = LocalDateTime.now().plusDays(1).withHour(17).withMinute(0);
        Reservation res2 = new Reservation("R002", room1, user2, tomorrow3pm, tomorrow5pm, 2);
        system.makeReservation(res2); // Should fail - conflict!

        // Test success - different room
        Reservation res3 = new Reservation("R003", room2, user2, tomorrow3pm, tomorrow5pm, 8);
        system.makeReservation(res3); // Should succeed

        // Display all reservations
        System.out.println("\n=== All Reservations ===");
        system.displayAllReservations();

        // Find available rooms
        System.out.println("\n=== Available Rooms Tomorrow 2-4pm ===");
        ArrayList<Room> available = system.findAvailableRooms(tomorrow2pm, tomorrow4pm, 5);
        for (Room room : available) {
            System.out.println(room.getName());
        }

        // Test more scenarios...
    }
}
