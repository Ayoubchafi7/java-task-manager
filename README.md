# SmartTask Manager

Object-oriented Java 21 task and calendar application with planning
algorithms and tests.

**In 30 seconds:** problem — tasks have dependencies and appointments
can clash, so a simple list is not enough. Result — dependency graph
with cycle detection, sweep-line conflict detection, knapsack day
planner, events and CSV persistence, checked against naive reference
implementations in tests. Start — `mvn -B verify`, then
`java -cp target/classes smarttask.Main`.

```text
model -> service -> repository        algorithm: graph, calendar, planning
event: sealed TaskEvent records       factory: recurring tasks
```

**Design decision:** `Task` and `Appointment` have no common start/end
base class, because a task has a due date and an appointment has an
interval. They only share the small `TitledItem` view, which keeps the
Liskov substitution principle intact (details under Architecture).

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

**18 tests, all passing**, including edge cases (touching appointments,
zero capacity, empty inputs). CI runs `mvn -B verify` on GitHub on
every push; JaCoCo coverage is generated during that build.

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
- No sync, user accounts or notifications outside the console

## Author

Ayoub Chafi — Applied Artificial Intelligence, specialisation
KI & Embedded Systems, FH Westküste
