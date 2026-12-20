package smarttask.service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import smarttask.algorithm.DependencyGraph;
import smarttask.event.TaskEvent;
import smarttask.event.TaskEventListener;
import smarttask.exception.InvalidTaskException;
import smarttask.exception.TaskAlreadyCompletedException;
import smarttask.exception.TaskNotFoundException;
import smarttask.factory.RecurringTaskFactory;
import smarttask.model.Priority;
import smarttask.model.Recurrence;
import smarttask.model.Task;
import smarttask.repository.InMemoryTaskRepository;
import smarttask.repository.Repository;

/** Application service. Dependencies arrive by constructor (injection). */
public class TaskManager {
  private final Repository<Task, UUID> repository;
  private final RewardSystem rewards;
  private final ReminderService reminderService;
  private final CalendarService calendar;
  private final Clock clock;
  private final List<TaskEventListener> listeners = new ArrayList<>();
  private final DependencyGraph graph = new DependencyGraph();

  public TaskManager() {
    this(
        new InMemoryTaskRepository(),
        new RewardSystem(),
        new ReminderService(),
        new CalendarService(),
        Clock.systemDefaultZone());
  }

  public TaskManager(
      Repository<Task, UUID> repo,
      RewardSystem rewards,
      ReminderService reminders,
      CalendarService calendar,
      Clock clock) {
    this.repository = repo;
    this.rewards = rewards;
    this.reminderService = reminders;
    this.calendar = calendar;
    this.clock = clock;
    listeners.add(rewards);
    repository.findAll().forEach(t -> graph.addNode(t.getId()));
  }

  public void addListener(TaskEventListener l) {
    listeners.add(l);
  }

  private void fire(TaskEvent e) {
    listeners.forEach(l -> l.onEvent(e));
  }

  public Task addTask(String title, String category, Priority p, LocalDate due) {
    return addTask(title, category, p, due, Duration.ofMinutes(60));
  }

  public Task addTask(
      String title, String category, Priority p, LocalDate due, Duration estimated) {
    Task t = new Task(title, category, p, due, LocalDate.now(clock), estimated);
    repository.save(t);
    graph.addNode(t.getId());
    fire(new TaskEvent.TaskCreated(t));
    return t;
  }

  public Task addExisting(Task t) {
    repository.save(t);
    graph.addNode(t.getId());
    fire(new TaskEvent.TaskCreated(t));
    return t;
  }

  public Optional<Task> findById(UUID id) {
    return repository.findById(id);
  }

  public Task requireTask(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new TaskNotFoundException("Task not found: " + id));
  }

  public boolean deleteTask(UUID id) {
    Optional<Task> t = repository.findById(id);
    boolean r = repository.deleteById(id);
    if (r) t.ifPresent(x -> fire(new TaskEvent.TaskDeleted(x)));
    return r;
  }

  public void addDependency(UUID prerequisite, UUID dependent) {
    requireTask(prerequisite);
    requireTask(dependent);
    graph.addDependency(prerequisite, dependent);
  }

  /** Returns a copy, so outside code cannot change the internal graph. */
  public DependencyGraph getGraph() {
    return graph.copy();
  }

  public boolean isBlocked(Task t) {
    Set<UUID> done =
        getTasks().stream().filter(Task::isDone).map(Task::getId).collect(Collectors.toSet());
    return graph.isBlocked(t.getId(), done);
  }

  public void completeTask(Task task) {
    completeTask(task, task.getEstimatedDuration());
  }

  public void completeTask(Task task, Duration actual) {
    if (task.isDone())
      throw new TaskAlreadyCompletedException("Task already completed: " + task.getTitle());
    if (isBlocked(task))
      throw new InvalidTaskException(
          "Task is blocked by unfinished prerequisites: " + task.getTitle());
    task.markDone(LocalDate.now(clock), actual);
    repository.save(task);
    fire(new TaskEvent.TaskCompleted(task));
  }

  public List<Task> getTasks() {
    return repository.findAll();
  }

  public List<Task> openTasks() {
    return getTasks().stream()
        .filter(t -> !t.isDone())
        .sorted(Comparator.comparing(Task::getDueDate))
        .toList();
  }

  /** Comparator is already the strategy interface, so no custom sorting interface is needed. */
  public List<Task> sorted(Comparator<Task> comparator) {
    return openTasks().stream().sorted(comparator).toList();
  }

  public List<Task> sortedByPriority() {
    return sorted(
        Comparator.comparing(Task::getPriority)
            .reversed()
            .thenComparing(Task::getDueDate)
            .thenComparing(Task::getCreatedDate));
  }

  public List<Task> overdueTasks(LocalDate today) {
    return getTasks().stream().filter(t -> t.isOverdue(today)).toList();
  }

  public void checkOverdue() {
    LocalDate today = LocalDate.now(clock);
    overdueTasks(today).forEach(t -> fire(new TaskEvent.TaskOverdue(t, today)));
  }

  public double completionRate() {
    List<Task> all = getTasks();
    return all.isEmpty() ? 0 : 100.0 * all.stream().filter(Task::isDone).count() / all.size();
  }

  public List<String> reminders(LocalDateTime now, Duration w) {
    return reminderService.remindersFor(getTasks(), calendar.getAppointments(), now, w);
  }

  public List<Task> search(String keyword) {
    if (keyword == null) throw new InvalidTaskException("Search keyword must not be null");
    String n = keyword.toLowerCase();
    return getTasks().stream()
        .filter(
            t ->
                t.getTitle().toLowerCase().contains(n) || t.getCategory().toLowerCase().contains(n))
        .toList();
  }

  public List<Task> tasksByPriority(Priority p) {
    return getTasks().stream().filter(t -> t.getPriority() == p).toList();
  }

  public Map<String, Long> tasksPerCategory() {
    return getTasks().stream()
        .collect(Collectors.groupingBy(Task::getCategory, Collectors.counting()));
  }

  public List<Task> dueWithinDays(int days, LocalDate today) {
    return openTasks().stream().filter(t -> !t.getDueDate().isAfter(today.plusDays(days))).toList();
  }

  public Task addRecurringTask(
      String title, String category, Priority p, LocalDate first, Recurrence rec, int occurrences) {
    if (occurrences < 1)
      throw new InvalidTaskException("Occurrences must be at least 1: " + occurrences);
    List<Task> created =
        new RecurringTaskFactory()
            .create(title, category, p, first, rec, occurrences, Duration.ofMinutes(60));
    created.forEach(this::addExisting);
    return created.get(0);
  }

  public String weeklyReport(LocalDate today) {
    long done = getTasks().stream().filter(Task::isDone).count();
    return "Weekly report\nTasks total: "
        + getTasks().size()
        + "\nCompleted: "
        + done
        + " ("
        + completionRate()
        + "%)\nOpen: "
        + openTasks().size()
        + "\nOverdue: "
        + overdueTasks(today).size()
        + "\nReward points: "
        + rewards.getPoints()
        + " | Level: "
        + rewards.getLevel()
        + " | Badge: "
        + rewards.getBadge()
        + "\nPer category: "
        + tasksPerCategory();
  }

  public String exportReport(LocalDate today) {
    StringBuilder r = new StringBuilder(weeklyReport(today));
    r.append("\n\nOpen tasks by priority:\n");
    sortedByPriority().forEach(t -> r.append("- ").append(t).append("\n"));
    r.append("\nUpcoming appointments:\n");
    calendar.upcoming(10).forEach(a -> r.append("- ").append(a).append("\n"));
    return r.toString();
  }

  public RewardSystem getRewards() {
    return rewards;
  }

  public CalendarService getCalendar() {
    return calendar;
  }
}
