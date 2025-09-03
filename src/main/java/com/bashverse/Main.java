package com.bashverse;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            printHelp();
            return;
        }

        TaskManager manager = new TaskManager();
        String command = args[0];

        try {
            switch (command) {
                case "add":
                    // Expected: add "description"
                    if (args.length < 2) {
                        System.out.println("Please provide a task description.");
                    } else {
                        String description = args[1];
                        manager.addTask(description);
                    }
                    break;

                case "update":
                    // Expected: update id "new description"
                    if (args.length < 3) {
                        System.out.println("Please provide task id and new description.");
                    } else {
                        int id = Integer.parseInt(args[1]);
                        String newDescription = args[2];
                        manager.updateTask(id, newDescription);
                    }
                    break;

                case "delete":
                    // Expected: delete id
                    if (args.length < 2) {
                        System.out.println("Please provide task id to delete.");
                    } else {
                        int id = Integer.parseInt(args[1]);
                        manager.deleteTask(id);
                    }
                    break;

                case "mark-in-progress":
                    // Expected: mark-in-progress id
                    if (args.length < 2) {
                        System.out.println("Please provide task id to mark in progress.");
                    } else {
                        int id = Integer.parseInt(args[1]);
                        manager.markTask(id, "in-progress");
                    }
                    break;

                case "mark-done":
                    // Expected: mark-done id
                    if (args.length < 2) {
                        System.out.println("Please provide task id to mark done.");
                    } else {
                        int id = Integer.parseInt(args[1]);
                        manager.markTask(id, "done");
                    }
                    break;

                case "list":
                    // Expected: list [status]
                    if (args.length == 1) {
                        manager.listTasks(null);
                    } else {
                        manager.listTasks(args[1]);
                    }
                    break;

                default:
                    System.out.println("Unknown command: " + command);
                    printHelp();
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid id format.");
        }
    }

    private static void printHelp() {
        System.out.println("Task Tracker CLI Usage:");
        System.out.println("  add \"description\"                Add a new task");
        System.out.println("  update id \"new description\"     Update task description");
        System.out.println("  delete id                        Delete a task");
        System.out.println("  mark-in-progress id              Mark a task as in progress");
        System.out.println("  mark-done id                    Mark a task as done");
        System.out.println("  list [todo|in-progress|done]     List tasks optionally filtered by status");
    }
}
