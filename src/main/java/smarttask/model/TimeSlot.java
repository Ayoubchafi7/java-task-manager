package smarttask.model;

import java.time.Duration;
import java.time.LocalDateTime;

/** Validated time interval. */
public record TimeSlot(LocalDateTime start, LocalDateTime end) {
  public TimeSlot {
    if (start == null || end == null || !end.isAfter(start))
      throw new IllegalArgumentException("end must be after start");
  }

  public Duration duration() {
    return Duration.between(start, end);
  }

  public boolean overlaps(TimeSlot o) {
    return start.isBefore(o.end) && o.start.isBefore(end);
  }
}
