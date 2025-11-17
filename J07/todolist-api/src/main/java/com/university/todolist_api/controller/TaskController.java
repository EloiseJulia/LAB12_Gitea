package com.university.todolist_api.controller;

import com.university.todolist_api.model.Task;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private Long nextId = 1L;

    public TaskController() {
        tasks.add(createTask("Buy groceries", "Milk, eggs, bread"));
        tasks.add(createTask("Study Spring Boot", "Complete Week 5 exercises"));
        tasks.add(createTask("Call dentist", "Schedule appointment"));
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return tasks;
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @PostMapping
    public Task createNewTask(@RequestBody Task task) {
        task.setId(nextId++);
        task.setStatus("TODO");
        task.setCreatedAt(getCurrentTimestamp());
        tasks.add(task);
        return task;
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task updatedTask) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                task.setTitle(updatedTask.getTitle());
                task.setDescription(updatedTask.getDescription());
                task.setStatus(updatedTask.getStatus());
                return task;
            }
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public boolean deleteTask(@PathVariable Long id) {
        return tasks.removeIf(task -> task.getId().equals(id));
    }

    @GetMapping("/status/{status}")
    public List<Task> getTasksByStatus(@PathVariable String status) {
        return tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    private Task createTask(String title, String description) {
        Task task = new Task();
        task.setId(nextId++);
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus("TODO");
        task.setCreatedAt(getCurrentTimestamp());
        return task;
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}