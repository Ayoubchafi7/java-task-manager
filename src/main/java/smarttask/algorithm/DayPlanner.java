package smarttask.algorithm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import smarttask.model.Task;

/** 0/1 knapsack by dynamic programming in 15-minute units: O(n*W). */
public class DayPlanner {
  public record Plan(List<Task> tasks, int totalScore, int usedMinutes) {}

  public Plan plan(List<Task> candidates, Map<UUID, Integer> scores, int availableMinutes) {
    int capacity = Math.max(0, availableMinutes / 15);
    int n = candidates.size();
    int[] weight = new int[n];
    for (int i = 0; i < n; i++)
      weight[i] = (int) Math.ceil(candidates.get(i).getEstimatedDuration().toMinutes() / 15.0);
    int[][] dp = new int[n + 1][capacity + 1];
    for (int i = 1; i <= n; i++)
      for (int c = 0; c <= capacity; c++) {
        dp[i][c] = dp[i - 1][c];
        if (weight[i - 1] <= c)
          dp[i][c] =
              Math.max(
                  dp[i][c],
                  dp[i - 1][c - weight[i - 1]]
                      + scores.getOrDefault(candidates.get(i - 1).getId(), 0));
      }
    List<Task> chosen = new ArrayList<>();
    int c = capacity;
    for (int i = n; i > 0; i--)
      if (dp[i][c] != dp[i - 1][c]) {
        chosen.add(candidates.get(i - 1));
        c -= weight[i - 1];
      }
    Collections.reverse(chosen);
    int used = chosen.stream().mapToInt(t -> (int) t.getEstimatedDuration().toMinutes()).sum();
    return new Plan(chosen, dp[n][capacity], used);
  }
}
