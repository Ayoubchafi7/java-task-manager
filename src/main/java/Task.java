public class Task {
    private final String title;
    private boolean done;
    public Task(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title must not be empty");
        this.title = title.trim();
    }
    public String getTitle() { return title; }
    public boolean isDone() { return done; }
    public void markDone() { this.done = true; }
    @Override public String toString() { return (done ? "[x] " : "[ ] ") + title; }
}
