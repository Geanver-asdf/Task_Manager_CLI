package org.example;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TaskService {
    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    public List<Task> getAllSorted() {
        List<Task> tasks = repo.loadAll();
        tasks.sort(Comparator
                .comparing(Task::isDone)
                .thenComparing(Task::getCreatedAt)
                .thenComparingInt(Task::getId));
        return tasks;
    }

    public Task addTask(String title) {
        int newId = generateId();
        Task t = new Task(newId, title, TaskStatus.TODO, LocalDateTime.now());
        repo.upsert(t);
        return t;
    }

    public boolean deleteTask(int id) {
        return repo.deleteById(id);
    }

    public Task markDone(int id) {
        Task t = repo.findById(id).orElseThrow(() ->
                new NoSuchElementException("Task with id " + id + " not found"));
        t.markDone();
        repo.upsert(t);
        return t;
    }

    public Task markTodo(int id) {
        Task t = repo.findById(id).orElseThrow(() ->
                new NoSuchElementException("Task with id " + id + " not found"));
        t.markTodo();
        repo.upsert(t);
        return t;
    }

    public List<Task> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        String k = keyword.trim().toLowerCase(Locale.ROOT);

        return repo.loadAll()
                .stream()
                .filter(t -> t.getTitle().toLowerCase(Locale.ROOT).contains(k))
                .sorted(Comparator.comparingInt(Task::getId))
                .collect(Collectors.toList());
    }

    private int generateId() {
        List<Task> tasks = repo.loadAll();
        int maxId = 0;
        for (Task t : tasks) {
            maxId = Math.max(maxId, t.getId());
        }
        return maxId + 1;
    }
}