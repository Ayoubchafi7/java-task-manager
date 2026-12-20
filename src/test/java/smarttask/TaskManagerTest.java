package smarttask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import smarttask.exception.AppointmentConflictException;
import smarttask.exception.DataStorageException;
import smarttask.exception.InvalidTaskException;
import smarttask.exception.TaskAlreadyCompletedException;
import smarttask.model.Appointment;
import smarttask.model.Priority;
import smarttask.model.Recurrence;
import smarttask.model.Task;
import smarttask.repository.CsvTaskRepository;
import smarttask.repository.InMemoryTaskRepository;
import smarttask.service.CalendarService;
import smarttask.service.ConsoleReminder;
import smarttask.service.DeadlineReminder;
import smarttask.service.ReminderService;
import smarttask.service.RewardSystem;
import smarttask.service.StreakTracker;
import smarttask.service.TaskManager;

class TaskManagerTest {
  static final LocalDate TODAY = LocalDate.of(2026, 12, 19);
  static final Clock CLOCK =
      Clock.fixed(
          TODAY.atStartOfDay(ZoneId.of("Europe/Berlin")).toInstant(), ZoneId.of("Europe/Berlin"));

  TaskManager manager() {
    return new TaskManager(
        new InMemoryTaskRepository(),
        new RewardSystem(),
        new ReminderService(List.of(new ConsoleReminder(), new DeadlineReminder()), CLOCK),
        new CalendarService(CLOCK),
        CLOCK);
  }

  @Test
  void oldBehaviourStillWorks() {
    TaskManager m = manager();
    Task task = m.addTask("Study Java", "Study", Priority.HIGH, TODAY.plusDays(1));
    m.completeTask(task);
    assertEquals(20, m.getRewards().getPoints());
    assertEquals(100.0, m.completionRate());
    m.getCalendar()
        .addAppointment(
            new Appointment(
                "Lecture",
                TODAY.plusDays(1).atTime(10, 0),
                TODAY.plusDays(1).atTime(12, 0),
                "Heide"));
    assertEquals(1, m.getCalendar().upcoming(1).size());
    m.addTask("Tomorrow task", "Study", Priority.MEDIUM, TODAY.plusDays(1));
    assertTrue(
        m.reminders(TODAY.atTime(9, 0), Duration.ofHours(2)).stream()
            .anyMatch(r -> r.contains("Due tomorrow")));
    assertEquals(1, m.search("java").size());
    assertEquals(2L, m.tasksPerCategory().get("Study"));
    m.addRecurringTask("Daily review", "Study", Priority.LOW, TODAY, Recurrence.DAILY, 3);
    assertEquals(3, m.search("Daily review").size());
    assertEquals(Priority.MEDIUM, m.sortedByPriority().get(0).getPriority());
    assertTrue(m.weeklyReport(TODAY).contains("Weekly report"));
    assertTrue(m.exportReport(TODAY).contains("Open tasks by priority"));
  }

  @Test
  void validationAndDoubleComplete() {
    assertThrows(InvalidTaskException.class, () -> new Task(" ", "Study", Priority.HIGH, TODAY));
    assertThrows(InvalidTaskException.class, () -> new Task("X", "Study", null, TODAY));
    TaskManager m = manager();
    Task t = m.addTask("X", "Study", Priority.HIGH, TODAY);
    m.completeTask(t);
    assertThrows(TaskAlreadyCompletedException.class, () -> m.completeTask(t));
    assertEquals(20, m.getRewards().getPoints());
  }

  @Test
  void appointmentValidationAndConflict() {
    assertThrows(
        InvalidTaskException.class,
        () -> new Appointment("X", TODAY.atTime(12, 0), TODAY.atTime(10, 0), ""));
    CalendarService c = new CalendarService(CLOCK);
    c.addAppointment(new Appointment("A", TODAY.atTime(10, 0), TODAY.atTime(12, 0), ""));
    assertThrows(
        AppointmentConflictException.class,
        () -> c.addAppointment(new Appointment("B", TODAY.atTime(11, 0), TODAY.atTime(13, 0), "")));
  }

  @Test
  void repositoryAndCsv(@TempDir Path dir) throws Exception {
    Path file = dir.resolve("tasks.csv");
    CsvTaskRepository repo = new CsvTaskRepository(file);
    Task a = new Task("A, B", "Study", Priority.HIGH, TODAY);
    repo.save(a);
    assertEquals("A, B", new CsvTaskRepository(file).findById(a.getId()).orElseThrow().getTitle());
    assertTrue(repo.findById(UUID.randomUUID()).isEmpty());
    Files.writeString(
        file,
        "id,title,category,priority,dueDate,createdDate,estimatedMinutes,actualMinutes,done,completedDate\n"
            + "bad,line\n");
    assertThrows(DataStorageException.class, () -> new CsvTaskRepository(file));
  }

  @Test
  void integrationCsvManager(@TempDir Path dir) {
    CsvTaskRepository repo = new CsvTaskRepository(dir.resolve("t.csv"));
    TaskManager m =
        new TaskManager(
            repo,
            new RewardSystem(),
            new ReminderService(List.of(), CLOCK),
            new CalendarService(CLOCK),
            CLOCK);
    Task t = m.addTask("Persist", "Study", Priority.LOW, TODAY);
    m.completeTask(t);
    assertTrue(
        new CsvTaskRepository(dir.resolve("t.csv")).findById(t.getId()).orElseThrow().isDone());
  }

  @Test
  void monthlyRecurrenceClamps() {
    TaskManager m = manager();
    m.addRecurringTask(
        "Rent", "Home", Priority.HIGH, LocalDate.of(2026, 1, 31), Recurrence.MONTHLY, 3);
    List<LocalDate> dates = m.getTasks().stream().map(Task::getDueDate).sorted().toList();
    assertEquals(
        List.of(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 28), LocalDate.of(2026, 3, 31)),
        dates);
  }

  @Test
  void smallInputErrorsAreHandled() {
    TaskManager m = manager();
    Task a = m.addTask("A", "Study", Priority.HIGH, TODAY);
    Task b = m.addTask("B", "Study", Priority.HIGH, TODAY);
    m.addDependency(a.getId(), b.getId());
    // Changing the returned graph must not change the manager's graph.
    m.getGraph().addDependency(b.getId(), a.getId());
    assertTrue(m.getGraph().prerequisitesOf(a.getId()).isEmpty());
    assertThrows(InvalidTaskException.class, () -> m.search(null));
    assertThrows(
        InvalidTaskException.class,
        () -> m.addRecurringTask("X", "Study", Priority.LOW, TODAY, Recurrence.DAILY, 0));
  }

  @Test
  void streaks() {
    var s =
        new StreakTracker()
            .calculate(
                List.of(TODAY.minusDays(2), TODAY.minusDays(1), TODAY, TODAY.minusDays(10)), TODAY);
    assertEquals(3, s.current());
    assertEquals(3, s.longest());
    assertEquals(0, new StreakTracker().calculate(List.of(), TODAY).current());
  }

  @Test
  void events() {
    TaskManager m = manager();
    List<String> seen = new ArrayList<>();
    m.addListener(
        e -> {
          switch (e) {
            case smarttask.event.TaskEvent.TaskCreated c -> seen.add("created");
            case smarttask.event.TaskEvent.TaskCompleted c -> seen.add("completed");
            case smarttask.event.TaskEvent.TaskDeleted c -> seen.add("deleted");
            case smarttask.event.TaskEvent.TaskOverdue c -> seen.add("overdue");
          }
        });
    Task t = m.addTask("X", "S", Priority.LOW, TODAY.minusDays(1));
    m.checkOverdue();
    m.completeTask(t);
    m.deleteTask(t.getId());
    assertEquals(List.of("created", "overdue", "completed", "deleted"), seen);
  }

  @Test
  void managerEdgeCases() {
    TaskManager m = manager();
    // Empty manager: no tasks, completion rate is defined, search finds nothing.
    assertTrue(m.getTasks().isEmpty());
    assertEquals(0.0, m.completionRate());
    assertTrue(m.search("anything").isEmpty());
    assertTrue(m.search("").isEmpty());
    // Zero-length appointment and zero/negative estimate are rejected.
    assertThrows(
        InvalidTaskException.class,
        () -> new Appointment("X", TODAY.atTime(10, 0), TODAY.atTime(10, 0), ""));
    assertThrows(
        InvalidTaskException.class,
        () ->
            new Task(
                "X",
                "Study",
                Priority.HIGH,
                TODAY,
                TODAY,
                java.time.Duration.ZERO));
    // Back-to-back appointments in the calendar do not conflict.
    CalendarService c = new CalendarService(CLOCK);
    c.addAppointment(new Appointment("A", TODAY.atTime(10, 0), TODAY.atTime(11, 0), ""));
    c.addAppointment(new Appointment("B", TODAY.atTime(11, 0), TODAY.atTime(12, 0), ""));
    assertEquals(2, c.upcoming(7).size());
    assertThrows(IllegalArgumentException.class, () -> c.upcoming(-1));
  }
}
