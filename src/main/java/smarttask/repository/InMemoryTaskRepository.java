package smarttask.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import smarttask.model.Task;

public class InMemoryTaskRepository implements Repository<Task, UUID> {
  private final Map<UUID, Task> data = new LinkedHashMap<>();

  public Task save(Task t) {
    data.put(t.getId(), t);
    return t;
  }

  public Optional<Task> findById(UUID id) {
    return Optional.ofNullable(data.get(id));
  }

  public List<Task> findAll() {
    return List.copyOf(data.values());
  }

  public boolean deleteById(UUID id) {
    return data.remove(id) != null;
  }
}
