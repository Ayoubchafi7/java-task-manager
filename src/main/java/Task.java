import java.time.LocalDate;
import java.util.Objects;

public class Task {
    private final String title;
    private final String category;
    private final Priority priority;
    private final LocalDate dueDate;
    private boolean done;

    public Task(String title, String category, Priority priority, LocalDate dueDate) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title must not be empty");
        this.title = title.trim();
        this.category = (category == null || category.isBlank()) ? "General" : category.trim();
        this.priority = Objects.requireNonNull(priority, "priority");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate");
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isDone() { return done; }
    public int getRewardPoints() { return priority.getRewardPoints(); }
    public boolean isOverdue(LocalDate today) { return !done && dueDate.isBefore(today); }
    public void markDone() { this.done = true; }

    @Override public String toString() {
        return (done ? "[x] " : "[ ] ") + title + " | " + category + " | " + priority
                + " | due " + dueDate + " | +" + getRewardPoints() + " points";
    }
}
