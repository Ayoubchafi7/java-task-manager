package smarttask.algorithm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import smarttask.model.Task;

/** Transparent rule-based score with reasons. */
public class RuleBasedScorer implements TaskScorer {
  public Score score(Task t, LocalDate today, int dependents) {
    int value = 0;
    List<String> reasons = new ArrayList<>();
    int p =
        switch (t.getPriority()) {
          case URGENT -> 40;
          case HIGH -> 30;
          case MEDIUM -> 15;
          case LOW -> 5;
        };
    value += p;
    reasons.add("+" + p + " priority " + t.getPriority());
    long days = ChronoUnitDays.between(today, t.getDueDate());
    int d = days < 0 ? 35 : days == 0 ? 30 : days == 1 ? 20 : days <= 3 ? 10 : 0;
    if (d > 0) {
      value += d;
      reasons.add("+" + d + (days < 0 ? " overdue" : " due in " + days + " days"));
    }
    if (dependents > 0) {
      int x = dependents * 10;
      value += x;
      reasons.add("+" + x + " blocks " + dependents + " tasks");
    }
    long mins = t.getEstimatedDuration().toMinutes();
    if (mins <= 30) {
      value += 5;
      reasons.add("+5 short task");
    }
    return new Score(value, List.copyOf(reasons));
  }

  private static class ChronoUnitDays {
    static long between(LocalDate a, LocalDate b) {
      return java.time.temporal.ChronoUnit.DAYS.between(a, b);
    }
  }

  /** Top-k with a min-heap of size k: O(n log k). */
  public List<Task> topK(List<Task> tasks, int k, LocalDate today, DependencyGraph graph) {
    if (k <= 0) return List.of();
    PriorityQueue<Task> heap =
        new PriorityQueue<>(
            Comparator.comparingInt(
                t -> score(t, today, graph.dependentsOf(t.getId()).size()).value()));
    for (Task t : tasks) {
      heap.add(t);
      if (heap.size() > k) heap.poll();
    }
    List<Task> out = new ArrayList<>(heap);
    out.sort(
        Comparator.comparingInt(
                (Task t) -> score(t, today, graph.dependentsOf(t.getId()).size()).value())
            .reversed());
    return out;
  }
}
