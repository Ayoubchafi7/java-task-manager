package smarttask;

import java.time.Clock;
import java.util.List;
import smarttask.repository.InMemoryTaskRepository;
import smarttask.service.CalendarService;
import smarttask.service.ConsoleReminder;
import smarttask.service.DeadlineReminder;
import smarttask.service.PriorityReminder;
import smarttask.service.ReminderService;
import smarttask.service.RewardSystem;
import smarttask.service.TaskManager;

/** Builds the object graph in one place. */
public class AppConfig {
  public static TaskManager createDefault() {
    Clock clock = Clock.systemDefaultZone();
    RewardSystem rewards = new RewardSystem();
    ReminderService reminders =
        new ReminderService(
            List.of(new ConsoleReminder(), new DeadlineReminder(), new PriorityReminder()), clock);
    return new TaskManager(
        new InMemoryTaskRepository(), rewards, reminders, new CalendarService(clock), clock);
  }
}
