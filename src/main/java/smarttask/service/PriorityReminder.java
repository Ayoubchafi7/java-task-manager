package smarttask.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.Priority;
import smarttask.model.Task;

public class PriorityReminder implements Reminder {
  public boolean supports(Task t, LocalDateTime now) {
    return !t.isDone() && (t.getPriority() == Priority.HIGH || t.getPriority() == Priority.URGENT);
  }

  public List<String> send(List<Task> tasks, List<Appointment> a, LocalDateTime now, Duration w) {
    return tasks.stream()
        .filter(t -> supports(t, now))
        .map(t -> "High priority: " + t.getTitle())
        .toList();
  }
}
