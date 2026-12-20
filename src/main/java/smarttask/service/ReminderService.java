package smarttask.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.Task;

public class ReminderService {
  private final List<Reminder> reminders;
  private final Clock clock;

  public ReminderService() {
    this(List.of(new ConsoleReminder(), new DeadlineReminder()), Clock.systemDefaultZone());
  }

  public ReminderService(List<Reminder> reminders, Clock clock) {
    this.reminders = List.copyOf(reminders);
    this.clock = clock;
  }

  public List<String> remindersFor(List<Task> tasks, List<Appointment> appts) {
    return remindersFor(tasks, appts, LocalDateTime.now(clock), Duration.ofHours(2));
  }

  public List<String> remindersFor(
      List<Task> tasks, List<Appointment> appts, LocalDateTime now, Duration w) {
    List<String> out = new ArrayList<>();
    for (Reminder r : reminders) out.addAll(r.send(tasks, appts, now, w));
    return out;
  }

  public void printReminders(List<Task> t, List<Appointment> a, LocalDateTime now, Duration w) {
    List<String> r = remindersFor(t, a, now, w);
    if (r.isEmpty()) System.out.println("No reminders.");
    else r.forEach(x -> System.out.println("Reminder: " + x));
  }
}
