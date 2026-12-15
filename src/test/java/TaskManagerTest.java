import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskManagerTest {
    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        Task task = manager.addTask("Study Java", "Study", Priority.HIGH, LocalDate.now().plusDays(1));
        manager.completeTask(task);
        assert manager.getRewards().getPoints() == 20;
        assert manager.completionRate() == 100.0;

        manager.getCalendar().addAppointment(new Appointment(
                "Lecture", LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), "Heide"));
        assert manager.getCalendar().upcoming(1).size() == 1;
        manager.addTask("Tomorrow task", "Study", Priority.MEDIUM, LocalDate.now().plusDays(1));
        assert manager.reminders(LocalDateTime.now(), java.time.Duration.ofHours(2)).stream()
                .anyMatch(r -> r.contains("Due tomorrow"));
        assert manager.search("java").size() == 1;
        assert manager.tasksPerCategory().get("Study") == 2L;
        manager.addRecurringTask("Daily review", "Study", Priority.LOW,
                LocalDate.now(), Recurrence.DAILY, 3);
        assert manager.search("Daily review").size() == 3;
        assert manager.sortedByPriority().get(0).getPriority() == Priority.MEDIUM;
        assert manager.weeklyReport(LocalDate.now()).contains("Weekly report");
        assert manager.exportReport(LocalDate.now()).contains("Open tasks by priority");
        try {
            java.nio.file.Path tmp = java.nio.file.Files.createTempFile("tasks", ".csv");
            TaskRepository repo = new TaskRepository();
            repo.save(java.util.List.of(new Task("A, B", "Study", Priority.HIGH, LocalDate.now())), tmp);
            assert repo.load(tmp).get(0).getTitle().equals("A, B");
            assert manager.getCalendar().upcoming(5, LocalDateTime.now().plusDays(10)).isEmpty();
        } catch (java.io.IOException e) {
            throw new AssertionError(e);
        }
        System.out.println("All tests passed.");
    }
}
