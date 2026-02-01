package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {

    private TaskService service;
    private InMemoryTaskRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemoryTaskRepository();
        service = new TaskService(repo);
    }

    @Test
    void addTask_creates_todo_task_with_incremented_id() {
        Task t1 = service.addTask("First");
        Task t2 = service.addTask("Second");

        assertEquals(1, t1.getId());
        assertEquals(2, t2.getId());

        assertEquals(TaskStatus.TODO, t1.getStatus());
        assertEquals("First", t1.getTitle());
    }

    @Test
    void markDone_changes_task_status() {
        Task t = service.addTask("Do homework");
        assertFalse(t.isDone());

        Task done = service.markDone(t.getId());
        assertTrue(done.isDone());
    }

    @Test
    void deleteTask_removes_task() {
        Task t = service.addTask("Temp");
        assertTrue(service.deleteTask(t.getId()));
        assertFalse(service.deleteTask(t.getId()));
    }

    @Test
    void search_finds_by_substring_case_insensitive() {
        service.addTask("Buy Milk");
        service.addTask("Clean room");
        service.addTask("buy bread");

        List<Task> found = service.search("BUY");
        assertEquals(2, found.size());

        assertTrue(found.stream().anyMatch(t -> t.getTitle().equals("Buy Milk")));
        assertTrue(found.stream().anyMatch(t -> t.getTitle().equals("buy bread")));
    }

    @Test
    void markDone_unknown_id_throws() {
        assertThrows(NoSuchElementException.class, () -> service.markDone(999));
    }

    @Test
    void getAllSorted_done_tasks_are_last() {
        Task a = service.addTask("A");
        Task b = service.addTask("B");
        Task c = service.addTask("C");

        service.markDone(b.getId());

        List<Task> sorted = service.getAllSorted();
        assertEquals(3, sorted.size());

        assertEquals(a.getId(), sorted.get(0).getId());
        assertEquals(c.getId(), sorted.get(1).getId());
        assertEquals(b.getId(), sorted.get(2).getId());
    }

    static class InMemoryTaskRepository implements TaskRepository {
        private final Map<Integer, Task> map = new HashMap<>();

        @Override
        public List<Task> loadAll() {
            return new ArrayList<>(map.values());
        }

        @Override
        public void saveAll(List<Task> tasks) {
            map.clear();
            for (Task t : tasks) {
                map.put(t.getId(), t);
            }
        }

        @Override
        public Optional<Task> findById(int id) {
            return Optional.ofNullable(map.get(id));
        }

        @Override
        public void upsert(Task task) {
            map.put(task.getId(), task);
        }

        @Override
        public boolean deleteById(int id) {
            return map.remove(id) != null;
        }
    }
}