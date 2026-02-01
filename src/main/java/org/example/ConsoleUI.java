package org.example;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleUI {
    private final TaskService service;

    public ConsoleUI(TaskService service) {
        this.service = service;
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Task Manager CLI");
        ReportPrinter.printHelp();

        while (true) {
            String line = InputUtils.readLine(sc, "> ").trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();
            String arg = parts.length > 1 ? parts[1].trim() : "";

            try {
                switch (cmd) {
                    case "add" -> {
                        if (arg.isEmpty()) {
                            System.out.println("Usage: add <title>");
                            break;
                        }
                        Task created = service.addTask(arg);
                        System.out.println("Added: " + created);
                    }
                    case "list" -> {
                        List<Task> tasks = service.getAllSorted();
                        ReportPrinter.printTasks(tasks);
                    }
                    case "done" -> {
                        int id = parseIdOrAsk(sc, arg);
                        Task t = service.markDone(id);
                        System.out.println("Updated: " + t);
                    }
                    case "todo" -> {
                        int id = parseIdOrAsk(sc, arg);
                        Task t = service.markTodo(id);
                        System.out.println("Updated: " + t);
                    }
                    case "del" -> {
                        int id = parseIdOrAsk(sc, arg);
                        boolean ok = service.deleteTask(id);
                        System.out.println(ok ? "Deleted." : "Task not found.");
                    }
                    case "search" -> {
                        if (arg.isEmpty()) {
                            System.out.println("Usage: search <keyword>");
                            break;
                        }
                        List<Task> found = service.search(arg);
                        ReportPrinter.printTasks(found);
                    }
                    case "help" -> ReportPrinter.printHelp();
                    case "exit" -> {
                        System.out.println("Bye.");
                        return;
                    }
                    default -> System.out.println("Unknown command. Type 'help'.");
                }
            } catch (NoSuchElementException e) {
                System.out.println(e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e);
            }
        }
    }

    private int parseIdOrAsk(Scanner sc, String arg) {
        if (arg != null && !arg.isBlank()) {
            try {
                return Integer.parseInt(arg);
            } catch (NumberFormatException ignored) {}
        }
        return InputUtils.readInt(sc, "Enter id: ");
    }
}