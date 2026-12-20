package smarttask.exception;

/** Domain exception. Unchecked: callers cannot meaningfully recover at every call site. */
public class DataStorageException extends TaskManagerException {
  public DataStorageException(String message) {
    super(message);
  }

  public DataStorageException(String m, Throwable c) {
    super(m, c);
  }
}
