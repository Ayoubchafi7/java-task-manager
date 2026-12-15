import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads tasks as CSV, so data survives program restarts. */
public class TaskRepository {

    public void save(List<Task> tasks, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("title,category,priority,dueDate,done");
        for (Task task : tasks) {
            lines.add(String.join(",",
                    escape(task.getTitle()), escape(task.getCategory()),
                    task.getPriority().name(), task.getDueDate().toString(),
                    Boolean.toString(task.isDone())));
        }
        Files.write(file, lines);
    }

    public List<Task> load(Path file) throws IOException {
        List<Task> tasks = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            String[] parts = lines.get(i).split(",", -1);
            Task task = new Task(parts[0], parts[1],
                    Priority.valueOf(parts[2]), LocalDate.parse(parts[3]));
            if (Boolean.parseBoolean(parts[4])) task.markDone();
            tasks.add(task);
        }
        return tasks;
    }

    private String escape(String value) {
        return value.replace(",", " ");
    }
}
