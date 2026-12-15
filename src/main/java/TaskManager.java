import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    public Task addTask(String title) { Task t = new Task(title); tasks.add(t); return t; }
    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }
    public long openTaskCount() { return tasks.stream().filter(t -> !t.isDone()).count(); }
    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        manager.addTask("Learn Embedded Systems").markDone();
        manager.addTask("Improve Python project");
        manager.getTasks().forEach(System.out::println);
        System.out.println("Open tasks: " + manager.openTaskCount());
    }
}
