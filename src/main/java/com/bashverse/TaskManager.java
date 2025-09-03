package com.bashverse;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TaskManager {
    private static final String FILE_NAME = "tasks.json";
    private List<Task> tasks = new ArrayList<>();

    public TaskManager() {
        loadTasks();
    }

    // Load tasks from tasks.json file
    private void loadTasks() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                Files.write(file.toPath(), "[]".getBytes()); // create empty json array
            }
            String content = new String(Files.readAllBytes(Paths.get(FILE_NAME)));
            tasks = parseTasks(content);
        } catch (IOException e) {
            tasks = new ArrayList<>();
        }
    }

    // Save tasks to tasks.json file
    private void saveTasks() {
        String json = tasksToJson(tasks);
        try {
            Files.write(Paths.get(FILE_NAME), json.getBytes());
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    // Add a new task
    public void addTask(String description) {
        int newId = tasks.isEmpty() ? 1 : tasks.get(tasks.size() - 1).getId() + 1;
        String now = now();
        Task newTask = new Task(newId, description, "todo", now, now);
        tasks.add(newTask);
        saveTasks();
        System.out.println("Task added successfully (ID: " + newId + ")");
    }

    // Update task description
    public void updateTask(int id, String description) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setDescription(description);
                task.setUpdatedAt(now());
                saveTasks();
                System.out.println("Task updated successfully (ID: " + id + ")");
                return;
            }
        }
        System.out.println("Task not found.");
    }

    // Delete a task
    public void deleteTask(int id) {
        tasks.removeIf(task -> task.getId() == id);
        saveTasks();
        System.out.println("Task deleted (ID: " + id + ")");
    }

    // Mark as in-progress or done
    public void markTask(int id, String status) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setStatus(status);
                task.setUpdatedAt(now());
                saveTasks();
                System.out.println("Task marked as " + status + " (ID: " + id + ")");
                return;
            }
        }
        System.out.println("Task not found.");
    }

    // List tasks (all or by status)
    public void listTasks(String status) {
        for (Task task : tasks) {
            if (status == null || task.getStatus().equals(status)) {
                System.out.println(task.toString());
            }
        }
    }

    // ===== Helper methods =====

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    // Minimal JSON -> Task List (manual, for prototype; for production use a library)
    private List<Task> parseTasks(String json) {
        List<Task> result = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("[") || !json.endsWith("]")) return result;
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return result;
        // split naive, assuming no ',' in descriptions or other fields
        String[] items = json.split("\\},\\s*\\{");
        for (String item : items) {
            item = item.replace("{", "").replace("}", "");
            String[] fields = item.split(",");
            Map<String, String> values = new HashMap<>();
            for (String field : fields) {
                String[] kv = field.split(":");
                if (kv.length == 2) {
                    String key = kv[0].replace("\"", "").trim();      // Access first element kv[0]
                    String value = kv[1].replace("\"", "").trim();    // Access second element kv[1]
                    values.put(key, value);
                }

            }
            try {
                Task t = new Task(
                        Integer.parseInt(values.getOrDefault("id", "0")),
                        values.getOrDefault("description", ""),
                        values.getOrDefault("status", "todo"),
                        values.getOrDefault("createdAt", now()),
                        values.getOrDefault("updatedAt", now())
                );
                result.add(t);
            } catch (Exception ignored) {}
        }
        return result;
    }

    // Minimal Task List -> JSON
    private String tasksToJson(List<Task> tasks) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            sb.append("{");
            sb.append("\"id\":").append(t.getId()).append(",");
            sb.append("\"description\":\"").append(t.getDescription()).append("\",");
            sb.append("\"status\":\"").append(t.getStatus()).append("\",");
            sb.append("\"createdAt\":\"").append(t.getCreatedAt()).append("\",");
            sb.append("\"updatedAt\":\"").append(t.getUpdatedAt()).append("\"");
            sb.append("}");
            if (i < tasks.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}

