package org.example;

import java.util.List;

public class ReportPrinter {
    public static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("(no tasks)");
            return;
        }
        for (Task t : tasks) {
            System.out.println(t);
        }
    }

    public static void printHelp() {
        System.out.println("""
Commands:
  add <title>        - create a new task
  list               - show all tasks
  done <id>          - mark task as DONE
  todo <id>          - mark task as TODO
  del <id>           - delete a task
  search <keyword>   - search in task titles
  help               - show this help
  exit               - quit program
""");
    }
}