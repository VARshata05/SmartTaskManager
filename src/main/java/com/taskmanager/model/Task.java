package com.taskmanager.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task implements Comparable<Task> {

    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private boolean completed;
    private final LocalDateTime createdAt;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public Task(String title, String description, Priority priority) {
        this.id = "TASK-" + System.currentTimeMillis();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }
    public String getCreatedAtFormatted() {
        return createdAt.format(FORMATTER);
    }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getTypeLabel() {
        return "General";
    }

    @Override
    public int compareTo(Task other) {
        return Integer.compare(this.priority.getValue(), other.priority.getValue());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", priority, title, getTypeLabel());
    }
}