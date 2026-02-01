package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Task {
    private final int id;
    private String title;
    private TaskStatus status;
    private final LocalDateTime createdAt;

    public Task(int id, String title, TaskStatus status, LocalDateTime createdAt) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title cannot be empty");
        this.id = id;
        this.title = title.trim();
        this.status = status == null ? TaskStatus.TODO : status;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public void setTitle(String newTitle) {
        if (newTitle == null || newTitle.isBlank()) throw new IllegalArgumentException("Title cannot be empty");
        this.title = newTitle.trim();
    }

    public void markDone() {
        this.status = TaskStatus.DONE;
    }

    public void markTodo() {
        this.status = TaskStatus.TODO;
    }

    public String toStorageLine() {
        return id + "|" + status + "|" + escape(title) + "|" + createdAt;
    }

    public static Task fromStorageLine(String line) {
        if (line == null) throw new IllegalArgumentException("Bad storage line: null");
        line = line.trim();
        if (line.isEmpty()) throw new IllegalArgumentException("Bad storage line: " + line);

        String[] parts = splitEscaped(line, '|', 4);
        if (parts.length != 4) throw new IllegalArgumentException("Bad storage line: " + line);

        int id = Integer.parseInt(parts[0]);
        TaskStatus status = TaskStatus.valueOf(parts[1]);
        String title = unescape(parts[2]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[3]);

        return new Task(id, title, status, createdAt);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|");
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (escaped) {
                out.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else {
                out.append(c);
            }
        }
        if (escaped) {
            out.append('\\');
        }
        return out.toString();
    }

    private static String[] splitEscaped(String s, char delimiter, int expectedParts) {
        ArrayList<String> out = new ArrayList<>(expectedParts);
        StringBuilder cur = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (escaped) {
                cur.append(c);
                escaped = false;
                continue;
            }

            if (c == '\\') {
                escaped = true;
                cur.append(c);
                continue;
            }

            if (c == delimiter) {
                out.add(cur.toString());
                cur.setLength(0);

                if (out.size() == expectedParts - 1) {
                    cur.append(s.substring(i + 1));
                    out.add(cur.toString());
                    return out.toArray(new String[0]);
                }
                continue;
            }

            cur.append(c);
        }

        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("#%d [%s] %s (created: %s)",
                id,
                status,
                title,
                createdAt.format(fmt)
        );
    }
}