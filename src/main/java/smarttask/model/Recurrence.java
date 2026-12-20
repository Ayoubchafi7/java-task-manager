package smarttask.model;

import java.time.LocalDate;

public enum Recurrence {
  NONE,
  DAILY,
  WEEKLY,
  MONTHLY;

  public LocalDate nextDate(LocalDate d) {
    return switch (this) {
      case DAILY -> d.plusDays(1);
      case WEEKLY -> d.plusWeeks(1);
      case MONTHLY -> d.plusMonths(1);
      case NONE -> d;
    };
  }
}
