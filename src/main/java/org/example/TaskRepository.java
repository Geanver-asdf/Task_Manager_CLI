package org.example;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    List<Task> loadAll();
    void saveAll(List<Task> tasks);

    Optional<Task> findById(int id);
    void upsert(Task task);
    boolean deleteById(int id);
}