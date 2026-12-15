import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    private final RewardSystem rewards = new RewardSystem();
    private final CalendarService calendar = new CalendarService();

    public Task addTask(String title, String category, Priority priority, LocalDate dueDate) {
        Task task = new Task(title, category, priority, dueDate);
        tasks.add(task);
        return task;
    }

    public void completeTask(Task task) {
        if (task.isDone()) return;
        task.markDone();
        rewards.award(task);
    }

    public List<Task> openTasks() {
        return tasks.stream().filter(t -> !t.isDone())
                .sorted(Comparator.comparing(Task::getDueDate)).toList();
    }

    public List<Task> overdueTasks(LocalDate today) {
        return tasks.stream().filter(t -> t.isOverdue(today)).toList();
    }

    public double completionRate() {
        if (tasks.isEmpty()) return 0.0;
        long done = tasks.stream().filter(Task::isDone).count();
        return 100.0 * done / tasks.size();
    }

    public List<Task> getTasks() { return List.copyOf(tasks); }

    public List<String> reminders(LocalDateTime now, Duration soonWindow) {
        return new ReminderService().remindersFor(tasks, calendar.getAppointments(), now, soonWindow);
    }

    public List<Task> search(String keyword) {
        String needle = keyword.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(needle)
                        || t.getCategory().toLowerCase().contains(needle))
                .toList();
    }

    public List<Task> tasksByPriority(Priority priority) {
        return tasks.stream().filter(t -> t.getPriority() == priority).toList();
    }

    public Map<String, Long> tasksPerCategory() {
        return tasks.stream().collect(Collectors.groupingBy(Task::getCategory, Collectors.counting()));
    }

    public List<Task> dueWithinDays(int days, LocalDate today) {
        return openTasks().stream()
                .filter(t -> !t.getDueDate().isAfter(today.plusDays(days)))
                .toList();
    }

    public Task addRecurringTask(String title, String category, Priority priority,
                                 LocalDate firstDue, Recurrence recurrence, int occurrences) {
        Task first = null;
        LocalDate due = firstDue;
        for (int i = 0; i < occurrences; i++) {
            Task task = addTask(title, category, priority, due);
            if (first == null) first = task;
            due = recurrence.nextDate(due);
        }
        return first;
    }

    public String weeklyReport(LocalDate today) {
        long done = tasks.stream().filter(Task::isDone).count();
        return "Weekly report\n"
                + "Tasks total: " + tasks.size() + "\n"
                + "Completed: " + done + " (" + completionRate() + "%)\n"
                + "Open: " + openTasks().size() + "\n"
                + "Overdue: " + overdueTasks(today).size() + "\n"
                + "Reward points: " + rewards.getPoints()
                + " | Level: " + rewards.getLevel()
                + " | Badge: " + rewards.getBadge() + "\n"
                + "Per category: " + tasksPerCategory();
    }

    public List<Task> sortedByPriority() {
        return openTasks().stream()
                .sorted(Comparator.comparing(Task::getPriority).reversed()
                        .thenComparing(Task::getDueDate))
                .toList();
    }

    public String exportReport(LocalDate today) {
        StringBuilder report = new StringBuilder(weeklyReport(today));
        report.append("\n\nOpen tasks by priority:\n");
        sortedByPriority().forEach(t -> report.append("- ").append(t).append("\n"));
        report.append("\nUpcoming appointments:\n");
        calendar.upcoming(10).forEach(a -> report.append("- ").append(a).append("\n"));
        return report.toString();
    }

    public RewardSystem getRewards() { return rewards; }
    public CalendarService getCalendar() { return calendar; }

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        LocalDate today = LocalDate.now();

        Task embedded = manager.addTask("Learn Embedded Systems", "Study", Priority.HIGH, today.plusDays(2));
        manager.addTask("Improve Python project", "Programming", Priority.MEDIUM, today.plusDays(4));
        manager.addTask("Prepare job application", "Career", Priority.URGENT, today.plusDays(1));
        manager.completeTask(embedded);

        manager.getCalendar().addAppointment(new Appointment(
                "University lecture", today.atTime(10, 0), today.atTime(12, 0), "FH Westkueste"));
        manager.getCalendar().addAppointment(new Appointment(
                "Job interview preparation", today.plusDays(1).atTime(15, 0),
                today.plusDays(1).atTime(16, 0), "Online"));

        System.out.println("Open tasks:");
        manager.openTasks().forEach(System.out::println);
        System.out.println("Completion rate: " + manager.completionRate() + "%");
        System.out.println("Reward points: " + manager.getRewards().getPoints());
        System.out.println("Level: " + manager.getRewards().getLevel()
                + " | Badge: " + manager.getRewards().getBadge());
        System.out.println("Reminders:");
        manager.reminders(LocalDateTime.now(), Duration.ofHours(2))
                .forEach(r -> System.out.println("Reminder: " + r));
        System.out.println("Upcoming appointments:");
        manager.getCalendar().upcoming(5).forEach(System.out::println);
    }
}
