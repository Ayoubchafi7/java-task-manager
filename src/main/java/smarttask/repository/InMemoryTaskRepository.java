package smarttask.repository;
import smarttask.model.Task; import java.util.*;
public class InMemoryTaskRepository implements Repository<Task,UUID>{
 private final Map<UUID,Task> data=new LinkedHashMap<>();
 public Task save(Task t){data.put(t.getId(),t);return t;}
 public Optional<Task> findById(UUID id){return Optional.ofNullable(data.get(id));}
 public List<Task> findAll(){return List.copyOf(data.values());}
 public boolean deleteById(UUID id){return data.remove(id)!=null;}
}
