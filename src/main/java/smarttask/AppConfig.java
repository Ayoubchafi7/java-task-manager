package smarttask;
import smarttask.repository.*; import smarttask.service.*; import java.time.Clock; import java.util.List;
/** Builds the object graph in one place. */
public class AppConfig{
 public static TaskManager createDefault(){
  Clock clock=Clock.systemDefaultZone();RewardSystem rewards=new RewardSystem();
  ReminderService reminders=new ReminderService(List.of(new ConsoleReminder(),new DeadlineReminder(),new PriorityReminder()),clock);
  return new TaskManager(new InMemoryTaskRepository(),rewards,reminders,new CalendarService(clock),clock);}
}
