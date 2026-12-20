package smarttask.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import smarttask.exception.InvalidTaskException;
import smarttask.exception.TaskAlreadyCompletedException;

/** A task with immutable identity and validated state transitions. */
public class Task implements TitledItem {
  private final UUID id;
  private final String title;
  private final String category;
  private final Priority priority;
  private final LocalDate dueDate;
  private final LocalDate createdDate;
  private final Duration estimatedDuration;
  private Duration actualDuration;
  private boolean done;
  private LocalDate completedDate;

  public Task(String title, String category, Priority priority, LocalDate dueDate) {
    this(
        UUID.randomUUID(),
        title,
        category,
        priority,
        dueDate,
        LocalDate.now(),
        Duration.ofMinutes(60),
        null,
        false,
        null);
  }

  public Task(
      String title,
      String category,
      Priority priority,
      LocalDate dueDate,
      LocalDate createdDate,
      Duration estimated) {
    this(
        UUID.randomUUID(),
        title,
        category,
        priority,
        dueDate,
        createdDate,
        estimated,
        null,
        false,
        null);
  }

  public Task(
      UUID id,
      String title,
      String category,
      Priority priority,
      LocalDate dueDate,
      LocalDate createdDate,
      Duration estimated,
      Duration actual,
      boolean done,
      LocalDate completedDate) {
    this.id = Objects.requireNonNull(id, "id");
    if (title == null || title.isBlank()) throw new InvalidTaskException("title must not be empty");
    if (priority == null) throw new InvalidTaskException("priority must not be null");
    this.title = title.trim();
    this.category = (category == null || category.isBlank()) ? "General" : category.trim();
    this.priority = priority;
    this.dueDate = Objects.requireNonNull(dueDate, "dueDate");
    this.createdDate = Objects.requireNonNull(createdDate, "createdDate");
    this.estimatedDuration = Objects.requireNonNull(estimated, "estimatedDuration");
    if (estimated.isNegative() || estimated.isZero())
      throw new InvalidTaskException("estimated duration must be positive");
    this.actualDuration = actual;
    this.done = done;
    this.completedDate = completedDate;
  }

  public UUID getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getCategory() {
    return category;
  }

  public Priority getPriority() {
    return priority;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public LocalDate getCreatedDate() {
    return createdDate;
  }

  public Duration getEstimatedDuration() {
    return estimatedDuration;
  }

  public Optional<Duration> getActualDuration() {
    return Optional.ofNullable(actualDuration);
  }

  public boolean isDone() {
    return done;
  }

  public Optional<LocalDate> getCompletedDate() {
    return Optional.ofNullable(completedDate);
  }

  public int getRewardPoints() {
    return priority.getRewardPoints();
  }

  public boolean isOverdue(LocalDate today) {
    return !done && dueDate.isBefore(today);
  }

  public LocalDate relevantDate() {
    return dueDate;
  }

  public void markDone() {
    markDone(LocalDate.now(), estimatedDuration);
  }

  public void markDone(LocalDate date, Duration actual) {
    if (done) throw new TaskAlreadyCompletedException("Task already completed: " + title);
    done = true;
    completedDate = Objects.requireNonNull(date);
    actualDuration = actual;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof Task t && id.equals(t.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return (done ? "[x] " : "[ ] ")
        + title
        + " | "
        + category
        + " | "
        + priority
        + " | due "
        + dueDate
        + " | +"
        + getRewardPoints()
        + " points";
  }
}
