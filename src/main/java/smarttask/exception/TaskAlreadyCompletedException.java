package smarttask.exception;

/** Domain exception. Unchecked: callers cannot meaningfully recover at every call site. */
public class TaskAlreadyCompletedException extends TaskManagerException {
  public TaskAlreadyCompletedException(String message) {
    super(message);
  }
}
