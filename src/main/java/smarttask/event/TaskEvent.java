package smarttask.event;

import java.time.LocalDate;
import smarttask.model.Task;

public sealed interface TaskEvent
    permits TaskEvent.TaskCreated,
        TaskEvent.TaskCompleted,
        TaskEvent.TaskDeleted,
        TaskEvent.TaskOverdue {
  Task task();

  record TaskCreated(Task task) implements TaskEvent {}

  record TaskCompleted(Task task) implements TaskEvent {}

  record TaskDeleted(Task task) implements TaskEvent {}

  record TaskOverdue(Task task, LocalDate today) implements TaskEvent {}
}
