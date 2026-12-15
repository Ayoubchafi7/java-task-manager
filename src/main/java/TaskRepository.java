import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
                    quote(task.getTitle()), quote(task.getCategory()),
                    task.getPriority().name(), task.getDueDate().toString(),
                    Boolean.toString(task.isDone())));
        }
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "tasks-", ".tmp");
        try {
            Files.write(temp, lines);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public List<Task> load(Path file) throws IOException {
        List<Task> tasks = new ArrayList<>();
        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            List<String> parts = parseLine(lines.get(i));
            if (parts.size() != 5) {
                throw new IOException("Invalid CSV line " + (i + 1) + ": expected 5 fields");
            }
            try {
                Task task = new Task(parts.get(0), parts.get(1),
                        Priority.valueOf(parts.get(2)), LocalDate.parse(parts.get(3)));
                if (Boolean.parseBoolean(parts.get(4))) task.markDone();
                tasks.add(task);
            } catch (RuntimeException e) {
                throw new IOException("Invalid CSV line " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return tasks;
    }

    private String quote(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"'); i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString()); current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
