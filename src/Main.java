import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static ArrayList<Task> tasks = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static final String FILE_NAME = "tasks.dat";

    public static void main(String[] args) {
        loadTasks(); // Load tasks from file at startup

        while (true) {
            System.out.println("\n=== Micro Task Timer ===");
            System.out.println("1️⃣  Add Task");
            System.out.println("2️⃣  View Tasks");
            System.out.println("3️⃣  Mark Task Completed");
            System.out.println("4️⃣  Exit");
            System.out.println("5️⃣  Start Pomodoro Timer");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> addTask();
                case 2 -> viewTasks();
                case 3 -> markTaskCompleted();
                case 4 -> {
                    printSummary();
                    saveTasks();
                    System.out.println("👋 Exiting... Goodbye!");
                    return;
                }
                case 5 -> startPomodoro();
                default -> System.out.println("⚠️ Invalid choice, try again.");
            }
        }
    }

    private static void addTask() {
        System.out.print("Enter task name: ");
        String name = scanner.nextLine();
        System.out.print("Enter duration in minutes: ");
        int duration = scanner.nextInt();
        scanner.nextLine();

        tasks.add(new Task(name, duration));
        System.out.println("✅ Task added successfully!");
        saveTasks();
    }

    private static void viewTasks() {
        if (tasks.isEmpty()) {
            System.out.println("📭 No tasks yet.");
        } else {
            System.out.println("\n--- Current Tasks ---");
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
            }
        }
    }

    private static void markTaskCompleted() {
        viewTasks();
        if (tasks.isEmpty()) return;

        System.out.print("Enter task number to mark completed: ");
        int index = scanner.nextInt() - 1;
        scanner.nextLine();

        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).markCompleted();
            System.out.println("🎉 Task marked as completed!");
            saveTasks();
        } else {
            System.out.println("⚠️ Invalid task number.");
        }
    }

    private static void runTimer(int minutes) throws InterruptedException {
        int totalSeconds = minutes * 60;
        for (int i = totalSeconds; i > 0; i--) {
            int min = i / 60;
            int sec = i % 60;
            System.out.print("\rTime Remaining: " + String.format("%02d", min) + ":" + String.format("%02d", sec));
            Thread.sleep(1000);
        }
        System.out.println();
    }

    private static void startPomodoro() {
        if (tasks.isEmpty()) {
            System.out.println("📭 No tasks available. Please add a task first.");
            return;
        }

        System.out.println("\n--- Select a Task for Pomodoro ---");
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
        System.out.print("Enter task number: ");
        int taskIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (taskIndex < 0 || taskIndex >= tasks.size()) {
            System.out.println("⚠️ Invalid task number.");
            return;
        }

        Task selectedTask = tasks.get(taskIndex);
        int focusMinutes = selectedTask.getDuration();

        System.out.println("\n🍅 Pomodoro Timer Started: " + focusMinutes + " minutes for \"" + selectedTask.getName() + "\"");

        try {
            runTimer(focusMinutes);
            selectedTask.markCompleted();
            System.out.println("\n🎉 Task \"" + selectedTask.getName() + "\" completed!");
            java.awt.Toolkit.getDefaultToolkit().beep();
            saveTasks();

            final int BREAK_MINUTES = 5;
            System.out.println("\n⏰ Take a 5-minute break!");
            runTimer(BREAK_MINUTES);
            System.out.println("\n✅ Break over! Ready for the next Pomodoro session.");
            java.awt.Toolkit.getDefaultToolkit().beep();

        } catch (InterruptedException e) {
            System.out.println("⚠️ Timer interrupted!");
            e.printStackTrace();
        }
    }

    // Save tasks to a file
    private static void saveTasks() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(tasks);
        } catch (IOException e) {
            System.out.println("⚠️ Error saving tasks.");
            e.printStackTrace();
        }
    }

    // Load tasks from a file
    private static void loadTasks() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            tasks = (ArrayList<Task>) in.readObject();
        } catch (FileNotFoundException e) {
            // No tasks file exists yet; start fresh
            tasks = new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("⚠️ Error loading tasks.");
            tasks = new ArrayList<>();
        }
    }

    // Print a summary report of tasks
    private static void printSummary() {
        long completed = tasks.stream().filter(Task::isCompleted).count();
        long pending = tasks.size() - completed;
        int totalFocusTime = tasks.stream().mapToInt(Task::getDuration).sum();

        System.out.println("\n--- Daily Summary ---");
        System.out.println("Total Tasks: " + tasks.size());
        System.out.println("Completed Tasks: " + completed);
        System.out.println("Pending Tasks: " + pending);
        System.out.println("Total Focus Time: " + totalFocusTime + " minutes");
        System.out.println("--------------------");
    }
}

