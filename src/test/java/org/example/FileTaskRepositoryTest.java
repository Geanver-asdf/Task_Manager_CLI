package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileTaskRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void upsert_and_findById_works() {
        Path file = tempDir.resolve("tasks.txt");
        TaskRepository repo = new FileTaskRepository(file.toString());

        Task t = new Task(1, "Hello", TaskStatus.TODO, LocalDateTime.of(2024, 12, 14, 12, 0));
        repo.upsert(t);

        Task restored = repo.findById(1).orElseThrow();
        assertEquals("Hello", restored.getTitle());
    }

    @Test
    void deleteById_removes_task() {
        Path file = tempDir.resolve("tasks.txt");
        TaskRepository repo = new FileTaskRepository(file.toString());

        repo.upsert(new Task(1, "A", TaskStatus.TODO, LocalDateTime.now()));
        repo.upsert(new Task(2, "B", TaskStatus.TODO, LocalDateTime.now()));

        assertTrue(repo.deleteById(1));
        assertFalse(repo.findById(1).isPresent());
        assertTrue(repo.findById(2).isPresent());
    }

    @Test
    void persistence_between_instances() {
        Path file = tempDir.resolve("tasks.txt");

        {
            TaskRepository repo1 = new FileTaskRepository(file.toString());
            repo1.upsert(new Task(1, "Persisted", TaskStatus.TODO, LocalDateTime.of(2026, 1, 20, 12, 0)));
        }

        {
            TaskRepository repo2 = new FileTaskRepository(file.toString());
            Task t = repo2.findById(1).orElseThrow();
            assertEquals("Persisted", t.getTitle());
        }
    }

    @Test
    void saveAll_overwrites_content() {
        Path file = tempDir.resolve("tasks.txt");
        TaskRepository repo = new FileTaskRepository(file.toString());

        repo.upsert(new Task(1, "Old", TaskStatus.TODO, LocalDateTime.now()));

        List<Task> newTasks = List.of(
                new Task(10, "NewA", TaskStatus.DONE, LocalDateTime.now()),
                new Task(11, "NewB", TaskStatus.TODO, LocalDateTime.now())
        );

        repo.saveAll(newTasks);

        assertFalse(repo.findById(1).isPresent());
        assertTrue(repo.findById(10).isPresent());
        assertTrue(repo.findById(11).isPresent());
    }
}