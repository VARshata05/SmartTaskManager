package com.taskmanager.service;

import com.taskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class TaskManager {

    private static final Logger LOGGER = Logger.getLogger(TaskManager.class.getName());

    private final PriorityQueue<Task> pendingTasks;
    private final List<Task> completedTasks;

    public TaskManager() {
        this.pendingTasks = new PriorityQueue<>();
        this.completedTasks = new ArrayList<>();
        LOGGER.info("TaskManager initialized.");
    }

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        pendingTasks.add(task);
        LOGGER.info("Task added: " + task.getTitle() + " [" + task.getPriority() + "]");
    }
    // Used when loading completed tasks from file
    public void addCompletedTask(Task task) {
        task.setCompleted(true);
        completedTasks.add(task);
        LOGGER.info("Loaded completed task: " + task.getTitle());
    }

    public boolean completeTask(String taskId) {
        Task found = pendingTasks.stream()
                .filter(task -> task.getId().equals(taskId))
                .findFirst()
                .orElse(null);

        if (found != null) {
            pendingTasks.remove(found);
            found.setCompleted(true);
            completedTasks.add(found);
            LOGGER.info("Task completed: " + found.getTitle());
            return true;
        }
        LOGGER.warning("Complete failed — task not found: " + taskId);
        return false;
    }

    public boolean deleteTask(String taskId) {
        Task found = pendingTasks.stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElse(null);

        if (found != null) {
            pendingTasks.remove(found);
            LOGGER.info("Task deleted: " + found.getTitle());
            return true;
        }
        return false;
    }

    public List<Task> getPendingTasks() {
        return pendingTasks.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Task> getCompletedTasks() {
        return new ArrayList<>(completedTasks);
    }

    public void clearAll() {
        pendingTasks.clear();
        completedTasks.clear();
        LOGGER.info("All tasks cleared.");
    }
}