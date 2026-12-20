package smarttask.exception;

/** Base domain exception. Unchecked: callers cannot recover at every call site. */
public abstract class TaskManagerException extends RuntimeException {
  public TaskManagerException(String message) {
    super(message);
  }

  public TaskManagerException(String message, Throwable cause) {
    super(message, cause);
  }
}
