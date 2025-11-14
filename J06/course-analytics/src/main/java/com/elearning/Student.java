package com.elearning;

public class Student {
    private String studentId;
    private String name;
    private int age;
    private String city;

    public Student(String studentId, String name, int age, String city) {
        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.city = city;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s, %d, from %s",
                studentId, name, age, city);
    }
}
