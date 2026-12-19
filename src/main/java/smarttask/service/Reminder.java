package smarttask.service;
import smarttask.model.*; import java.time.*; import java.util.List;
/** One reminder rule. New rules can be added without changing ReminderService. */
public interface Reminder{ boolean supports(Task task,LocalDateTime now); List<String> send(List<Task> tasks,List<Appointment> appointments,LocalDateTime now,Duration soonWindow); }
