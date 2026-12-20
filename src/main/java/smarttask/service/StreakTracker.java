package smarttask.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Current/longest productive-day streak in one pass after sorting: O(n log n). */
public class StreakTracker {
  public record Streak(int current, int longest) {}

  public Streak calculate(Collection<LocalDate> days, LocalDate today) {
    List<LocalDate> sorted = new ArrayList<>(new TreeSet<>(days));
    if (sorted.isEmpty()) return new Streak(0, 0);
    int longest = 1, run = 1;
    for (int i = 1; i < sorted.size(); i++) {
      if (sorted.get(i).equals(sorted.get(i - 1).plusDays(1))) run++;
      else run = 1;
      longest = Math.max(longest, run);
    }
    int current = 0;
    LocalDate cursor = sorted.get(sorted.size() - 1);
    if (cursor.equals(today) || cursor.equals(today.minusDays(1))) {
      Set<LocalDate> set = new HashSet<>(sorted);
      while (set.contains(cursor)) {
        current++;
        cursor = cursor.minusDays(1);
      }
    }
    return new Streak(current, longest);
  }
}
