package smarttask.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.Task;

public class ConsoleReminder implements Reminder {
  public boolean supports(Task t, LocalDateTime now) {
    return !t.isDone();
  }

  public List<String> send(
      List<Task> tasks, List<Appointment> appts, LocalDateTime now, Duration w) {
    List<String> out = new ArrayList<>();
    LocalDate tomorrow = now.toLocalDate().plusDays(1);
    for (Appointment a : appts) {
      if (!a.getStart().isAfter(now) && !a.getStart().isBefore(now.minus(w)))
        out.add("Starting now: " + a.getTitle() + " at " + a.getStart().toLocalTime());
      else if (a.getStart().isAfter(now) && !a.getStart().isAfter(now.plus(w)))
        out.add(
            "Reminder: "
                + a.getTitle()
                + " starts in "
                + Duration.between(now, a.getStart()).toMinutes()
                + " minutes at "
                + a.getStart().toLocalTime()
                + loc(a));
      else if (a.getStart().toLocalDate().equals(tomorrow))
        out.add("Tomorrow: " + a.getTitle() + " at " + a.getStart().toLocalTime() + loc(a));
    }
    return out;
  }

  private String loc(Appointment a) {
    return a.getLocation().isEmpty() ? "" : " in " + a.getLocation();
  }
}
