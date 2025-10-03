import java.io.Serializable;

/**
 * Represents a single task.
 * Implements Serializable for file storage.
 */
public class Task implements Serializable {
    private String name;
    private int duration; // in minutes
    private boolean completed;

    public Task(String name, int duration) {
        this.name = name;
        this.duration = duration;
        this.completed = false;
    }

    public String getName() { return name; }

    public int getDuration() { return duration; }

    public boolean isCompleted() { return completed; }

    public void markCompleted() { this.completed = true; }

    @Override
    public String toString() {
        return name + " (" + duration + " min) " + (completed ? "[✅ Done]" : "[⏳ Pending]");
    }
}
