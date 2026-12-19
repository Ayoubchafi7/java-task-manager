# SmartTask Manager

A clean object-oriented Java 21 project for tasks, calendar appointments,
rewards and planning algorithms. It demonstrates encapsulation,
interfaces, polymorphism, generics, sealed events, dependency injection
and hand-written algorithms with tests.

## Features

- Tasks with immutable UUID, category, priority, due date, estimated and
  actual duration, validation and one-time completion
- Reward points, levels and badges through a task-completed event
- Calendar appointments with overlap detection
- Reminder rules behind an interface: console, deadline and priority
- Generic `Repository<T, ID>` with in-memory and atomic CSV implementations
- Recurring tasks, including monthly dates clamped to shorter months
- Streak tracking for productive days
- Search, category statistics, weekly report and report export
- Reproducible time handling through injected `java.time.Clock`

## Architecture

```text
model       Task, Appointment, Priority, Recurrence, TimeSlot
service     TaskManager, CalendarService, ReminderService, RewardSystem
repository  Repository<T, ID>, InMemoryTaskRepository, CsvTaskRepository
exception   unchecked domain exception hierarchy
event       sealed TaskEvent records and listeners
factory     RecurringTaskFactory
algorithm   dependency, calendar, planning, scoring and prediction algorithms
```

`Task` and `Appointment` deliberately have no common start/end base
class: a task has a due date, an appointment has an interval. They only
share the small `TitledItem` view (title and relevant date), which keeps
the Liskov substitution principle intact.

Sorting uses `Comparator<Task>` directly. Comparator is already the
strategy interface, so a custom sorting interface would add no value.

Domain exceptions are unchecked because invalid input, missing tasks
and conflicts are programming or user-input errors that cannot be
recovered at every call site. Storage failures wrap `IOException` in
`DataStorageException` with a clear message.

## Algorithms

| Algorithm | Idea | Runtime | Test approach |
|---|---|---|---|
| Dependency graph | Adjacency list, Kahn topological sort, three-colour DFS cycle path | O(V+E) | order, blocked task, concrete cycle |
| Critical path | Earliest/latest start and slack in topological order | O(V+E) | hand-checked project duration and slack |
| Conflict detector | Sweep line after sorting by start | O(n log n + k) | 200 random cases, fixed seed, against naive O(n^2) |
| Free-slot finder | Merge occupied intervals, read gaps, optional buffer | O(n log n) | hand-checked slots with buffer |
| Day planner | 0/1 knapsack DP in 15-minute units with reconstruction | O(n*W) | 100 random cases against brute force, n=12 |
| Task scorer | Transparent rules with reasons, top-k min-heap | O(n log k) | reasons and top-1 check |
| Duration predictor | Least-squares linear regression and R-squared | O(n) | exact line y=2x+5, minimum 5 points |

### Conflict benchmark (measured locally, 2026-12-19)

| Appointments | Sweep line | Naive | Conflicts |
|---:|---:|---:|---:|
| 1,000 | 16 ms | 29 ms | 1,350 |
| 10,000 | 68 ms | 715 ms | 135,937 |
| 100,000 | 2,730 ms | skipped, too slow | 13,644,325 |

The 100,000 case is dominated by reporting 13.6 million conflict pairs,
not by sorting. Run it with:

```bash
java -cp target/classes smarttask.algorithm.ConflictBenchmark
```

## Build and test

```bash
mvn -B verify
java -cp target/classes smarttask.Main
```

Measured locally on 2026-12-19 with JUnit Platform Console and JaCoCo:
**15 tests, all passing. Line coverage 81.21 %, branch coverage
63.04 %.** Maven itself could not download plugins in the local sandbox
because its proxy rejected Maven's HTTP client; the same tests were run
directly with the JUnit console launcher, and CI runs `mvn -B verify`
on GitHub.

## What I learned

- Interfaces only help when there are real implementations behind them
- A fixed clock makes time-dependent tests reproducible
- Events decouple rewards from task completion
- A correct algorithm still needs a naive reference test
- Reporting all conflicts can cost more than finding them

## Limitations

- Console application only, no GUI or REST API
- CSV storage is single-user and not a database
- Day planner rounds durations up to 15-minute units
- Duration prediction is a simple linear model, not a trained ML system
- No unknown-word, sync, user accounts or notifications outside the console

## Author

Ayoub Chafi — Applied Artificial Intelligence, specialisation
KI & Embedded Systems, FH Westküste
