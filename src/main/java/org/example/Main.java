package org.example;

public class afMain {
    public static void main(String[] args) {
        TaskRepository repo = new FileTaskRepository("data/tasks.txt");
        TaskService service = new TaskService(repo);
        ConsoleUI ui = new ConsoleUI(service);
        ui.run();
    }
}