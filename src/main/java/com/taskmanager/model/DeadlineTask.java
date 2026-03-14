package com.taskmanager.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DeadlineTask extends Task {

    private LocalDate deadline;
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    public DeadlineTask(String title, String description, Priority priority, LocalDate deadline) {
        super(title, description, priority);
        this.deadline = deadline;
    }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public String getDeadlineFormatted() {
        return deadline != null ? deadline.format(DATE_FMT) : "No deadline";
    }

    @Override
    public String getTypeLabel() {
        return "Deadline: " + getDeadlineFormatted();
    }
}