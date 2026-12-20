package smarttask.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.Task;

public class DeadlineReminder implements Reminder {
  public boolean supports(Task t, LocalDateTime now) {
    return !t.isDone() && !t.getDueDate().isAfter(now.toLocalDate().plusDays(1));
  }

  public List<String> send(List<Task> tasks, List<Appointment> a, LocalDateTime now, Duration w) {
    List<String> out = new ArrayList<>();
    for (Task t : tasks) {
      if (!supports(t, now)) continue;
      if (t.getDueDate().equals(now.toLocalDate()))
        out.add("Due today: " + t.getTitle() + " (" + t.getPriority() + ")");
      else if (t.getDueDate().equals(now.toLocalDate().plusDays(1)))
        out.add("Due tomorrow: " + t.getTitle() + " (" + t.getPriority() + ")");
      else if (t.isOverdue(now.toLocalDate()))
        out.add("Overdue: " + t.getTitle() + " was due " + t.getDueDate());
    }
    return out;
  }
}
