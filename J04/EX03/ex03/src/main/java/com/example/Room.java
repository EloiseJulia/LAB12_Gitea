package com.example;

public class Room {
    private String roomId;
    private String name;
    private int capacity;
    private boolean hasProjector;

    public Room(String roomId, String name, int capacity, boolean hasProjector) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be null or empty");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }

        this.roomId = roomId;
        this.name = name;
        this.capacity = capacity;
        this.hasProjector = hasProjector;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean hasProjector() {
        return hasProjector;
    }

    public void displayInfo() {
        System.out.println("Room ID: " + roomId);
        System.out.println("Name: " + name);
        System.out.println("Capacity: " + capacity);
        System.out.println("Has Projector: " + (hasProjector ? "Yes" : "No"));
    }

    public boolean canAccommodate(int numberOfPeople) {
        return numberOfPeople > 0 && numberOfPeople <= capacity;
    }
}
