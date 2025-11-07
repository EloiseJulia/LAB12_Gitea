package com.student;

public class Room {
    private final String roomId;
    private final String name;
    private final int capacity;
    private final boolean hasProjector;

    public Room(String roomId, String name, int capacity, boolean hasProjector) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be null or empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be null or empty.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Room capacity must be greater than zero.");
        }
        this.roomId = roomId.trim();
        this.name = name.trim();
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

    public boolean canAccommodate(int numberOfPeople) {
        return numberOfPeople > 0 && numberOfPeople <= capacity;
    }

    public void displayInfo() {
        System.out.println("Room ID: " + roomId);
        System.out.println("Name: " + name);
        System.out.println("Capacity: " + capacity);
        System.out.println("Has projector: " + (hasProjector ? "Yes" : "No"));
    }
}

