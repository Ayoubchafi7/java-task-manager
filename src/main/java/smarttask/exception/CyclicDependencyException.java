package smarttask.exception;

import java.util.List;
import java.util.UUID;

public class CyclicDependencyException extends TaskManagerException {
  private final List<UUID> cycle;

  public CyclicDependencyException(List<UUID> cycle) {
    super("Cyclic dependency: " + cycle);
    this.cycle = List.copyOf(cycle);
  }

  public List<UUID> getCycle() {
    return cycle;
  }
}
