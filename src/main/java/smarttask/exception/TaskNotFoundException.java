package smarttask.exception;

/** Domain exception. Unchecked: callers cannot meaningfully recover at every call site. */
public class TaskNotFoundException extends TaskManagerException {
  public TaskNotFoundException(String message) {
    super(message);
  }
}
