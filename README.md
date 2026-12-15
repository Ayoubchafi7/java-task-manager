# Java Task Manager

A professional Java productivity application for managing tasks, appointments
and rewards. The project demonstrates object-oriented design, validation,
the Java Time API, streams and clean separation of responsibilities.

## Features

- Tasks with title, category, priority and due date
- Reward points for completed tasks, depending on priority
- Levels and achievement badges based on points and completed tasks
- Calendar appointments with start/end time, location and overlap detection
- Open, overdue and upcoming views
- Completion-rate statistics
- Reminders for appointments starting soon or tomorrow
- Reminders for tasks due today, due tomorrow or overdue
- CSV persistence: save and load tasks with `TaskRepository`
- Search by keyword, filter by priority, statistics per category
- Recurring tasks (daily, weekly, monthly)
- Weekly report with progress, rewards and categories
- Automatic priority sorting and full report export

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

## Author

Ayoub Chafi — Applied Artificial Intelligence, specialisation Embedded Systems.

## Architecture

```text
TaskManager -> CalendarService / RewardSystem / ReminderService
            -> TaskRepository (atomic CSV persistence)
```

## Build and test

```bash
javac -d out src/main/java/*.java src/test/java/*.java
java -ea -cp out TaskManagerTest
```
