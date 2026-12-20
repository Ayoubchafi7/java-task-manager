package smarttask.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import smarttask.exception.InvalidTaskException;

public class Appointment implements TitledItem {
  private final String title;
  private final LocalDateTime start;
  private final LocalDateTime end;
  private final String location;

  public Appointment(String title, LocalDateTime start, LocalDateTime end, String location) {
    if (title == null || title.isBlank()) throw new InvalidTaskException("title must not be empty");
    this.title = title.trim();
    this.start = Objects.requireNonNull(start);
    this.end = Objects.requireNonNull(end);
    if (!end.isAfter(start)) throw new InvalidTaskException("end must be after start");
    this.location = location == null ? "" : location.trim();
  }

  public String getTitle() {
    return title;
  }

  public LocalDateTime getStart() {
    return start;
  }

  public LocalDateTime getEnd() {
    return end;
  }

  public String getLocation() {
    return location;
  }

  public LocalDate relevantDate() {
    return start.toLocalDate();
  }

  public boolean overlaps(Appointment o) {
    return start.isBefore(o.end) && o.start.isBefore(end);
  }

  @Override
  public String toString() {
    return start
        + " - "
        + end.toLocalTime()
        + " | "
        + title
        + (location.isEmpty() ? "" : " | " + location);
  }
}
