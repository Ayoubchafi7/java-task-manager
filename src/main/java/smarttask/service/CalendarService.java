package smarttask.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import smarttask.exception.AppointmentConflictException;
import smarttask.model.Appointment;

public class CalendarService {
  private final List<Appointment> appointments = new ArrayList<>();
  private final Clock clock;

  public CalendarService() {
    this(Clock.systemDefaultZone());
  }

  public CalendarService(Clock clock) {
    this.clock = Objects.requireNonNull(clock);
  }

  public Appointment addAppointment(Appointment a) {
    for (Appointment e : appointments)
      if (e.overlaps(a))
        throw new AppointmentConflictException("appointment overlaps: " + e.getTitle());
    appointments.add(a);
    appointments.sort(Comparator.comparing(Appointment::getStart));
    return a;
  }

  public List<Appointment> appointmentsOn(LocalDate d) {
    return appointments.stream().filter(a -> a.getStart().toLocalDate().equals(d)).toList();
  }

  public List<Appointment> getAppointments() {
    return List.copyOf(appointments);
  }

  public List<Appointment> upcoming(int limit) {
    return upcoming(limit, LocalDateTime.now(clock));
  }

  public List<Appointment> upcoming(int limit, LocalDateTime now) {
    if (limit < 0) throw new IllegalArgumentException("limit");
    return appointments.stream().filter(a -> a.getEnd().isAfter(now)).limit(limit).toList();
  }
}
