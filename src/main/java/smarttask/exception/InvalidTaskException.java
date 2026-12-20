package smarttask.exception;

/** Domain exception. Unchecked: callers cannot meaningfully recover at every call site. */
public class InvalidTaskException extends TaskManagerException {
  public InvalidTaskException(String message) {
    super(message);
  }
}
