package smarttask.exception;

/** Domain exception. Unchecked: callers cannot meaningfully recover at every call site. */
public class AppointmentConflictException extends TaskManagerException {
  public AppointmentConflictException(String message) {
    super(message);
  }
}
