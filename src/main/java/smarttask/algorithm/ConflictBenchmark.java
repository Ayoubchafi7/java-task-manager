package smarttask.algorithm;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import smarttask.model.Appointment;

/** Manual benchmark: java -cp target/classes smarttask.algorithm.ConflictBenchmark */
public class ConflictBenchmark {
  public static void main(String[] args) {
    for (int n : new int[] {1000, 10000, 100000}) {
      List<Appointment> data = generate(n);
      ConflictDetector d = new ConflictDetector();
      long t0 = System.nanoTime();
      int sweep = d.findConflicts(data).size();
      long sweepMs = (System.nanoTime() - t0) / 1_000_000;
      long naiveMs = -1;
      int naive = -1;
      if (n <= 10000) {
        t0 = System.nanoTime();
        naive = d.findConflictsNaive(data).size();
        naiveMs = (System.nanoTime() - t0) / 1_000_000;
      }
      System.out.printf(
          "n=%d sweep=%d ms conflicts=%d naive=%s%n",
          n,
          sweepMs,
          sweep,
          naiveMs < 0 ? "skipped (too slow)" : naiveMs + " ms conflicts=" + naive);
    }
  }

  static List<Appointment> generate(int n) {
    Random r = new Random(42);
    List<Appointment> out = new ArrayList<>();
    LocalDateTime base = LocalDateTime.of(2026, 1, 1, 8, 0);
    for (int i = 0; i < n; i++) {
      LocalDateTime s = base.plusMinutes(r.nextInt(60 * 24 * 30));
      out.add(new Appointment("A" + i, s, s.plusMinutes(30 + r.nextInt(60)), ""));
    }
    return out;
  }
}
