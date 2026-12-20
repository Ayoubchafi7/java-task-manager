package smarttask;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import smarttask.algorithm.ConflictDetector;
import smarttask.algorithm.CriticalPathCalculator;
import smarttask.algorithm.DayPlanner;
import smarttask.algorithm.DependencyGraph;
import smarttask.algorithm.DurationPredictor;
import smarttask.algorithm.FreeSlotFinder;
import smarttask.algorithm.RuleBasedScorer;
import smarttask.exception.CyclicDependencyException;
import smarttask.model.Appointment;
import smarttask.model.Priority;
import smarttask.model.Task;
import smarttask.model.TimeSlot;

class AlgorithmTest {
  Task task(String title, int minutes, Priority p) {
    return new Task(
        title,
        "S",
        p,
        LocalDate.of(2026, 12, 20),
        LocalDate.of(2026, 12, 19),
        Duration.ofMinutes(minutes));
  }

  @Test
  void topoAndCycle() {
    Task a = task("A", 30, Priority.HIGH),
        b = task("B", 30, Priority.HIGH),
        c = task("C", 30, Priority.HIGH);
    DependencyGraph g = new DependencyGraph();
    g.addDependency(a.getId(), b.getId());
    g.addDependency(b.getId(), c.getId());
    assertEquals(List.of(a.getId(), b.getId(), c.getId()), g.topologicalOrder());
    assertTrue(g.isBlocked(b.getId(), Set.of()));
    assertFalse(g.isBlocked(b.getId(), Set.of(a.getId())));
    g.addDependency(c.getId(), a.getId());
    CyclicDependencyException e =
        assertThrows(CyclicDependencyException.class, g::topologicalOrder);
    assertEquals(e.getCycle().get(0), e.getCycle().get(e.getCycle().size() - 1));
  }

  @Test
  void criticalPath() {
    Task a = task("A", 60, Priority.HIGH),
        b = task("B", 30, Priority.HIGH),
        c = task("C", 90, Priority.HIGH);
    DependencyGraph g = new DependencyGraph();
    g.addDependency(a.getId(), b.getId());
    var r = new CriticalPathCalculator().calculate(List.of(a, b, c), g);
    assertEquals(90, r.projectDurationMinutes());
    assertEquals(0, r.timings().get(c.getId()).slack());
  }

  @Test
  void conflictsReferenceRandom() {
    Random random = new Random(42);
    ConflictDetector d = new ConflictDetector();
    for (int trial = 0; trial < 200; trial++) {
      List<Appointment> list = new ArrayList<>();
      LocalDateTime base = LocalDateTime.of(2026, 1, 1, 8, 0);
      for (int i = 0; i < 30; i++) {
        LocalDateTime s = base.plusMinutes(random.nextInt(600));
        list.add(new Appointment("A" + i, s, s.plusMinutes(15 + random.nextInt(120)), ""));
      }
      assertEquals(d.findConflictsNaive(list).size(), d.findConflicts(list).size());
    }
    assertTrue(d.findConflicts(List.of()).isEmpty());
  }

  @Test
  void freeSlots() {
    Appointment a =
        new Appointment(
            "A", LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 1, 11, 0), "");
    var free =
        new FreeSlotFinder()
            .findFreeSlots(
                List.of(a),
                new TimeSlot(
                    LocalDateTime.of(2026, 1, 1, 9, 0), LocalDateTime.of(2026, 1, 1, 12, 0)),
                Duration.ofMinutes(15));
    assertEquals(2, free.size());
    assertEquals(LocalTime.of(9, 45), free.get(0).end().toLocalTime());
  }

  @Test
  void dayPlannerReferenceRandom() {
    Random random = new Random(7);
    DayPlanner planner = new DayPlanner();
    for (int trial = 0; trial < 100; trial++) {
      int n = 12;
      List<Task> tasks = new ArrayList<>();
      Map<UUID, Integer> scores = new HashMap<>();
      for (int i = 0; i < n; i++) {
        Task t = task("T" + i, 15 * (1 + random.nextInt(8)), Priority.MEDIUM);
        tasks.add(t);
        scores.put(t.getId(), random.nextInt(50));
      }
      int capacity = 240;
      var plan = planner.plan(tasks, scores, capacity);
      int best = 0;
      for (int mask = 0; mask < (1 << n); mask++) {
        int mins = 0, score = 0;
        for (int i = 0; i < n; i++)
          if ((mask >> i & 1) == 1) {
            mins += tasks.get(i).getEstimatedDuration().toMinutes();
            score += scores.get(tasks.get(i).getId());
          }
        if (mins <= capacity) best = Math.max(best, score);
      }
      assertEquals(best, plan.totalScore());
    }
  }

  @Test
  void scorerAndTopK() {
    Task a = task("A", 30, Priority.URGENT), b = task("B", 120, Priority.LOW);
    DependencyGraph g = new DependencyGraph();
    g.addDependency(a.getId(), b.getId());
    RuleBasedScorer scorer = new RuleBasedScorer();
    var score = scorer.score(a, LocalDate.of(2026, 12, 19), 1);
    assertTrue(score.reasons().stream().anyMatch(r -> r.contains("blocks 1")));
    assertEquals(List.of(a), scorer.topK(List.of(b, a), 1, LocalDate.of(2026, 12, 19), g));
  }

  @Test
  void durationPredictor() {
    List<DurationPredictor.Point> points = new ArrayList<>();
    for (int x = 10; x <= 60; x += 10) points.add(new DurationPredictor.Point(x, 2 * x + 5));
    var model = new DurationPredictor().fit(points).orElseThrow();
    assertEquals(2.0, model.slope(), 1e-9);
    assertEquals(5.0, model.intercept(), 1e-9);
    assertEquals(1.0, model.rSquared(), 1e-9);
    assertTrue(new DurationPredictor().fit(points.subList(0, 4)).isEmpty());
  }

  @Test
  void algorithmEdgeCases() {
    // Touching appointments (end == next start) do not conflict.
    Appointment a =
        new Appointment(
            "A", LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 1, 11, 0), "");
    Appointment b =
        new Appointment(
            "B", LocalDateTime.of(2026, 1, 1, 11, 0), LocalDateTime.of(2026, 1, 1, 12, 0), "");
    assertTrue(new ConflictDetector().findConflicts(List.of(a, b)).isEmpty());
    // A fully booked window has no free slot.
    assertTrue(
        new FreeSlotFinder()
            .findFreeSlots(
                List.of(a),
                new TimeSlot(
                    LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 1, 11, 0)),
                Duration.ZERO)
            .isEmpty());
    // Zero capacity and a task longer than the day both plan nothing.
    Task longTask = task("Long", 600, Priority.HIGH);
    DayPlanner planner = new DayPlanner();
    assertTrue(planner.plan(List.of(longTask), Map.of(longTask.getId(), 10), 0).tasks().isEmpty());
    assertTrue(
        planner.plan(List.of(longTask), Map.of(longTask.getId(), 10), 60).tasks().isEmpty());
    assertTrue(planner.plan(List.of(), Map.of(), 240).tasks().isEmpty());
    // topK with k <= 0 and an empty graph are safe.
    RuleBasedScorer scorer = new RuleBasedScorer();
    assertTrue(scorer.topK(List.of(longTask), 0, LocalDate.of(2026, 12, 19), new DependencyGraph()).isEmpty());
    assertTrue(new DependencyGraph().topologicalOrder().isEmpty());
    // Constant estimates: slope 0, prediction is the mean, no division by zero.
    List<DurationPredictor.Point> flat =
        List.of(
            new DurationPredictor.Point(30, 40),
            new DurationPredictor.Point(30, 50),
            new DurationPredictor.Point(30, 60),
            new DurationPredictor.Point(30, 50),
            new DurationPredictor.Point(30, 50));
    var model = new DurationPredictor().fit(flat).orElseThrow();
    assertEquals(0.0, model.slope(), 1e-9);
    assertEquals(50.0, model.predict(30), 1e-9);
  }
}
