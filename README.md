# Java Task Manager

A Java productivity application for tasks, calendar appointments and
rewards. It demonstrates object-oriented design, validation, the Java
Time API, streams and clean separation of responsibilities.

## Features

- Tasks with title, category, priority and due date
- Reward points for completed tasks, depending on priority
- Levels and achievement badges based on points and completed tasks
- Calendar appointments with start/end time, location and overlap
  detection
- Open, overdue and upcoming views
- Completion-rate statistics and statistics per category
- Reminders for appointments starting soon or tomorrow, and for tasks
  due today, due tomorrow or overdue
- CSV persistence: save and load tasks with `TaskRepository`
  (atomic save, correct quoting)
- Search by keyword, filter by priority, automatic priority sorting
- Recurring tasks (daily, weekly, monthly)
- Weekly report with progress, rewards and categories, full report export

## Architecture

```text
TaskManager -> CalendarService / RewardSystem / ReminderService
            -> TaskRepository (atomic CSV persistence)
```

## Project structure

```text
src/main/java/
  Task.java            Task model with priority and due date
  Priority.java        Priority levels and reward points
  Appointment.java     Calendar appointment model
  CalendarService.java Appointment management and overlap checks
  RewardSystem.java    Points, levels and badges
  ReminderService.java Soon, tomorrow and overdue reminders
  TaskRepository.java  CSV save/load persistence
  Recurrence.java      Daily, weekly and monthly repetition
  TaskManager.java     Application logic and demo
src/test/java/
  TaskManagerTest.java Simple executable tests
```

## Run

```bash
javac -d out src/main/java/*.java
java -cp out TaskManager
```

## Test

```bash
javac -d out src/main/java/*.java src/test/java/*.java
java -ea -cp out TaskManagerTest
```

## What I learned

- Designing classes with one clear responsibility each
- Validating input early so invalid tasks cannot exist
- Why atomic file saving protects data when a program stops mid-write

## Next steps

- Maven or Gradle build with JUnit 5
- Save data in JSON or SQLite instead of CSV
- Simple GUI or REST API

## Author

Ayoub Chafi — Applied Artificial Intelligence, specialisation
KI & Embedded Systems, FH Westküste
