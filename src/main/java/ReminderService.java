import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReminderService {

    public List<String> remindersFor(List<Task> tasks, List<Appointment> appointments,
                                     LocalDateTime now, Duration soonWindow) {
        List<String> reminders = new ArrayList<>();
        LocalDate tomorrow = now.toLocalDate().plusDays(1);

        for (Appointment appointment : appointments) {
            if (!appointment.getStart().isAfter(now)
                    && !appointment.getStart().isBefore(now.minus(soonWindow))) {
                reminders.add("Starting now: " + appointment.getTitle()
                        + " at " + appointment.getStart().toLocalTime());
            } else if (appointment.getStart().isAfter(now)
                    && !appointment.getStart().isAfter(now.plus(soonWindow))) {
                long minutes = Duration.between(now, appointment.getStart()).toMinutes();
                reminders.add("Reminder: " + appointment.getTitle() + " starts in "
                        + minutes + " minutes at " + appointment.getStart().toLocalTime()
                        + locationText(appointment));
            } else if (appointment.getStart().toLocalDate().equals(tomorrow)) {
                reminders.add("Tomorrow: " + appointment.getTitle() + " at "
                        + appointment.getStart().toLocalTime() + locationText(appointment));
            }
        }

        for (Task task : tasks) {
            if (task.isDone()) continue;
            if (task.getDueDate().equals(now.toLocalDate())) {
                reminders.add("Due today: " + task.getTitle() + " (" + task.getPriority() + ")");
            } else if (task.getDueDate().equals(tomorrow)) {
                reminders.add("Due tomorrow: " + task.getTitle() + " (" + task.getPriority() + ")");
            } else if (task.isOverdue(now.toLocalDate())) {
                reminders.add("Overdue: " + task.getTitle() + " was due " + task.getDueDate());
            }
        }
        return reminders;
    }

    public void printReminders(List<Task> tasks, List<Appointment> appointments,
                               LocalDateTime now, Duration soonWindow) {
        List<String> reminders = remindersFor(tasks, appointments, now, soonWindow);
        if (reminders.isEmpty()) {
            System.out.println("No reminders.");
            return;
        }
        reminders.forEach(r -> System.out.println("🔔 " + r));
    }

    private String locationText(Appointment appointment) {
        return appointment.getLocation().isEmpty() ? "" : " in " + appointment.getLocation();
    }
}
