package smarttask.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.Task;

/** One reminder rule. New rules can be added without changing ReminderService. */
public interface Reminder {
  boolean supports(Task task, LocalDateTime now);

  List<String> send(
      List<Task> tasks, List<Appointment> appointments, LocalDateTime now, Duration soonWindow);
}
