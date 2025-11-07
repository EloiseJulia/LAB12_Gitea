package com.student;

public class User {
    private final String userId;
    private final String name;
    private final String email;
    private final String department;

    public User(String userId, String name, String email, String department) {
        this.userId = validateString(userId, "User ID");
        this.name = validateString(name, "User name");
        this.department = validateString(department, "Department");
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Email must be a valid address containing '@'.");
        }
        this.email = email.trim();
    }

    private String validateString(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty.");
        }
        return value.trim();
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public void displayInfo() {
        System.out.println("User ID: " + userId);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Department: " + department);
    }
}

