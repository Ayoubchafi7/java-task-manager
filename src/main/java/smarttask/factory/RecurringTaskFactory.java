package smarttask.factory;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import smarttask.model.Priority;
import smarttask.model.Recurrence;
import smarttask.model.Task;

/** Creates recurring tasks. Monthly dates clamp to the last day of shorter months. */
public class RecurringTaskFactory {
  public List<Task> create(
      String title,
      String category,
      Priority p,
      LocalDate first,
      Recurrence rec,
      int occurrences,
      Duration estimated) {
    if (occurrences < 0) throw new IllegalArgumentException("occurrences");
    List<Task> out = new ArrayList<>();
    LocalDate due = first;
    for (int i = 0; i < occurrences; i++) {
      out.add(new Task(title, category, p, due, first, estimated));
      due =
          switch (rec) {
            case DAILY -> due.plusDays(1);
            case WEEKLY -> due.plusWeeks(1);
            case MONTHLY -> monthly(first, i + 1);
            case NONE -> due;
          };
    }
    return out;
  }

  private LocalDate monthly(LocalDate first, int months) {
    YearMonth ym = YearMonth.from(first).plusMonths(months);
    return ym.atDay(Math.min(first.getDayOfMonth(), ym.lengthOfMonth()));
  }
}
