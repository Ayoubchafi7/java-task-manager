package smarttask;

import java.time.LocalDate;
import smarttask.model.Appointment;
import smarttask.model.Priority;
import smarttask.model.Task;
import smarttask.service.TaskManager;

public class Main {
  public static void main(String[] args) {
    TaskManager manager = AppConfig.createDefault();
    LocalDate today = LocalDate.now();
    Task embedded =
        manager.addTask("Learn Embedded Systems", "Study", Priority.HIGH, today.plusDays(2));
    manager.addTask("Improve Python project", "Programming", Priority.MEDIUM, today.plusDays(4));
    manager.addTask("Prepare job application", "Career", Priority.URGENT, today.plusDays(1));
    manager.completeTask(embedded);
    manager
        .getCalendar()
        .addAppointment(
            new Appointment(
                "University lecture", today.atTime(10, 0), today.atTime(12, 0), "FH Westkueste"));
    System.out.println("Open tasks:");
    manager.openTasks().forEach(System.out::println);
    System.out.println("Completion rate: " + manager.completionRate() + "%");
    System.out.println("Reward points: " + manager.getRewards().getPoints());
    System.out.println(manager.weeklyReport(today));
  }
}
