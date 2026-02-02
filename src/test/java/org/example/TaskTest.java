package org.example;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    @Test
    public void toStorageLine_and_fromStorageLine_roundTrip() {
        Task original = new Task(
                1,
                "Buy milk",
                TaskStatus.TODO,
                LocalDateTime.of(2024, 12, 14, 12, 0)
        );

        String line = original.toStorageLine();
        Task restored = Task.fromStorageLine(line);

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getTitle(), restored.getTitle());
        assertEquals(original.getStatus(), restored.getStatus());
        assertEquals(original.getCreatedAt(), restored.getCreatedAt());
    }

    @Test
    public void escaping_works_for_pipe_and_backslash() {
        Task original = new Task(
                5,
                "Title with | pipe and \\ slash",
                TaskStatus.TODO,
                LocalDateTime.of(2024, 12, 14, 12, 0)
        );

        String stored = original.toStorageLine();
        Task restored = Task.fromStorageLine(stored);

        assertEquals(original.getTitle(), restored.getTitle());
        assertEquals(original.getStatus(), restored.getStatus());
        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getCreatedAt(), restored.getCreatedAt());
    }

    @Test
    public void markDone_changes_status() {
        Task t = new Task(
                10,
                "Test",
                TaskStatus.TODO,
                LocalDateTime.now()
        );

        assertFalse(t.isDone());
        assertEquals(TaskStatus.TODO, t.getStatus());

        t.markDone();

        assertTrue(t.isDone());
        assertEquals(TaskStatus.DONE, t.getStatus());
    }

    @Test
    public void markTodo_changes_status_back() {
        Task t = new Task(
                11,
                "Switch status",
                TaskStatus.TODO,
                LocalDateTime.now()
        );

        t.markDone();
        assertTrue(t.isDone());
        assertEquals(TaskStatus.DONE, t.getStatus());

        t.markTodo();
        assertFalse(t.isDone());
        assertEquals(TaskStatus.TODO, t.getStatus());
    }

    @Test
    public void empty_title_should_throw() {
        assertThrows(IllegalArgumentException.class, () ->
                new Task(1, "   ", TaskStatus.TODO, LocalDateTime.now())
        );
    }

    @Test
    public void null_title_should_throw() {
        assertThrows(IllegalArgumentException.class, () ->
                new Task(1, null, TaskStatus.TODO, LocalDateTime.now())
        );
    }

    @Test
    public void setTitle_updates_title_trimmed() {
        Task t = new Task(
                20,
                "Old",
                TaskStatus.TODO,
                LocalDateTime.now()
        );

        t.setTitle("   New title   ");

        assertEquals("New title", t.getTitle());
    }

    @Test
    public void setTitle_empty_should_throw() {
        Task t = new Task(
                21,
                "Ok",
                TaskStatus.TODO,
                LocalDateTime.now()
        );

        assertThrows(IllegalArgumentException.class, () -> t.setTitle("   "));
    }
}