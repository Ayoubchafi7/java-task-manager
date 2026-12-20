package smarttask.service;

import smarttask.event.TaskEvent;
import smarttask.event.TaskEventListener;
import smarttask.model.Task;

public class RewardSystem implements TaskEventListener {
  private int points, completedTasks;

  public void onEvent(TaskEvent e) {
    if (e instanceof TaskEvent.TaskCompleted c) award(c.task());
  }

  public void award(Task t) {
    if (!t.isDone()) throw new IllegalStateException("task is not completed");
    points += t.getRewardPoints();
    completedTasks++;
  }

  public int getPoints() {
    return points;
  }

  public int getCompletedTasks() {
    return completedTasks;
  }

  public String getLevel() {
    return points >= 200
        ? "Expert"
        : points >= 100
            ? "Advanced"
            : points >= 50 ? "Intermediate" : points >= 20 ? "Beginner" : "Starter";
  }

  public String getBadge() {
    return completedTasks >= 20
        ? "Productivity Master"
        : completedTasks >= 10
            ? "Focused Worker"
            : completedTasks >= 5
                ? "Task Finisher"
                : completedTasks >= 1 ? "First Step" : "No badge yet";
  }
}
