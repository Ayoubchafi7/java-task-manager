package smarttask.repository;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import smarttask.exception.DataStorageException;
import smarttask.model.Priority;
import smarttask.model.Task;

/** CSV repository reusing atomic-save and quoting logic. */
public class CsvTaskRepository implements Repository<Task, UUID> {
  private final Path file;
  private final Map<UUID, Task> data = new LinkedHashMap<>();

  public CsvTaskRepository(Path file) {
    this.file = file;
    if (Files.exists(file)) loadAll().forEach(t -> data.put(t.getId(), t));
  }

  public synchronized Task save(Task t) {
    data.put(t.getId(), t);
    persist();
    return t;
  }

  public Optional<Task> findById(UUID id) {
    return Optional.ofNullable(data.get(id));
  }

  public List<Task> findAll() {
    return List.copyOf(data.values());
  }

  public synchronized boolean deleteById(UUID id) {
    boolean r = data.remove(id) != null;
    if (r) persist();
    return r;
  }

  public void saveAll(Collection<Task> tasks) {
    data.clear();
    tasks.forEach(t -> data.put(t.getId(), t));
    persist();
  }

  public List<Task> loadAll() {
    try {
      List<Task> out = new ArrayList<>();
      List<String> lines = Files.readAllLines(file);
      for (int i = 1; i < lines.size(); i++) {
        if (lines.get(i).isBlank()) continue;
        List<String> p = parseLine(lines.get(i));
        if (p.size() != 10)
          throw new DataStorageException(
              "Invalid CSV line " + (i + 1) + ": expected 10 fields", null);
        try {
          out.add(
              new Task(
                  UUID.fromString(p.get(0)),
                  p.get(1),
                  p.get(2),
                  Priority.valueOf(p.get(3)),
                  LocalDate.parse(p.get(4)),
                  LocalDate.parse(p.get(5)),
                  Duration.ofMinutes(Long.parseLong(p.get(6))),
                  p.get(7).isBlank() ? null : Duration.ofMinutes(Long.parseLong(p.get(7))),
                  Boolean.parseBoolean(p.get(8)),
                  p.get(9).isBlank() ? null : LocalDate.parse(p.get(9))));
        } catch (RuntimeException e) {
          throw new DataStorageException("Invalid CSV line " + (i + 1) + ": " + e.getMessage(), e);
        }
      }
      return out;
    } catch (IOException e) {
      throw new DataStorageException("Could not read " + file + ": " + e.getMessage(), e);
    }
  }

  private void persist() {
    List<String> lines = new ArrayList<>();
    lines.add(
        "id,title,category,priority,dueDate,createdDate,estimatedMinutes,actualMinutes,done,completedDate");
    for (Task t : data.values())
      lines.add(
          String.join(
              ",",
              t.getId().toString(),
              quote(t.getTitle()),
              quote(t.getCategory()),
              t.getPriority().name(),
              t.getDueDate().toString(),
              t.getCreatedDate().toString(),
              "" + t.getEstimatedDuration().toMinutes(),
              t.getActualDuration().map(d -> "" + d.toMinutes()).orElse(""),
              "" + t.isDone(),
              t.getCompletedDate().map(Object::toString).orElse("")));
    try {
      Path parent = file.toAbsolutePath().getParent();
      Files.createDirectories(parent);
      Path tmp = Files.createTempFile(parent, "tasks-", ".tmp");
      try {
        Files.write(tmp, lines);
        try {
          Files.move(
              tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
          Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
      } finally {
        Files.deleteIfExists(tmp);
      }
    } catch (IOException e) {
      throw new DataStorageException("Could not write " + file + ": " + e.getMessage(), e);
    }
  }

  private String quote(String v) {
    return (v.contains(",") || v.contains("\"") || v.contains("\n"))
        ? "\"" + v.replace("\"", "\"\"") + "\""
        : v;
  }

  private List<String> parseLine(String line) {
    List<String> f = new ArrayList<>();
    StringBuilder c = new StringBuilder();
    boolean q = false;
    for (int i = 0; i < line.length(); i++) {
      char ch = line.charAt(i);
      if (q) {
        if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
          c.append('"');
          i++;
        } else if (ch == '"') q = false;
        else c.append(ch);
      } else if (ch == '"') q = true;
      else if (ch == ',') {
        f.add(c.toString());
        c.setLength(0);
      } else c.append(ch);
    }
    f.add(c.toString());
    return f;
  }
}
