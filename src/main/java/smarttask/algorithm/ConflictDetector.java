package smarttask.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import smarttask.model.Appointment;

/**
 * Sweep line: sort by start, one pass with active appointments. O(n log n + k), k = reported pairs.
 */
public class ConflictDetector {
  public record Conflict(Appointment first, Appointment second) {}

  public List<Conflict> findConflicts(List<Appointment> input) {
    List<Appointment> sorted = new ArrayList<>(input);
    sorted.sort(Comparator.comparing(Appointment::getStart));
    List<Conflict> out = new ArrayList<>();
    List<Appointment> active = new ArrayList<>();
    for (Appointment a : sorted) {
      active.removeIf(x -> !x.getEnd().isAfter(a.getStart()));
      for (Appointment x : active) out.add(new Conflict(x, a));
      active.add(a);
    }
    return out;
  }

  /** Naive O(n^2) reference, used only for tests and benchmarking. */
  public List<Conflict> findConflictsNaive(List<Appointment> input) {
    List<Conflict> out = new ArrayList<>();
    for (int i = 0; i < input.size(); i++)
      for (int j = i + 1; j < input.size(); j++)
        if (input.get(i).overlaps(input.get(j))) out.add(new Conflict(input.get(i), input.get(j)));
    return out;
  }
}
