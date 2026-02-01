package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileTaskRepository implements TaskRepository {
    private final File file;
    private final Map<Integer, Task> cache = new HashMap<>();

    public FileTaskRepository(String filePath) {
        if (filePath == null || filePath.isBlank()) throw new IllegalArgumentException("filePath cannot be empty");
        this.file = new File(filePath);
        loadCache();
    }

    private void loadCache() {
        cache.clear();
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Task t = Task.fromStorageLine(line);
                cache.put(t.getId(), t);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to read tasks file: " + file.getAbsolutePath(), e);
        }
    }

    private void flushCache() {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file, false), StandardCharsets.UTF_8))) {

            List<Task> tasks = new ArrayList<>(cache.values());
            tasks.sort(Comparator.comparingInt(Task::getId));

            for (Task t : tasks) {
                bw.write(t.toStorageLine());
                bw.newLine();
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to write tasks file: " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public List<Task> loadAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public void saveAll(List<Task> tasks) {
        cache.clear();
        for (Task t : tasks) {
            cache.put(t.getId(), t);
        }
        flushCache();
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public void upsert(Task task) {
        cache.put(task.getId(), task);
        flushCache();
    }

    @Override
    public boolean deleteById(int id) {
        Task removed = cache.remove(id);
        if (removed != null) {
            flushCache();
            return true;
        }
        return false;
    }
}