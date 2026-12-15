import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CalendarService {
    private final List<Appointment> appointments = new ArrayList<>();

    public Appointment addAppointment(Appointment appointment) {
        for (Appointment existing : appointments) {
            if (existing.overlaps(appointment)) {
                throw new IllegalArgumentException("appointment overlaps: " + existing.getTitle());
            }
        }
        appointments.add(appointment);
        appointments.sort(Comparator.comparing(Appointment::getStart));
        return appointment;
    }

    public List<Appointment> appointmentsOn(LocalDate day) {
        return appointments.stream()
                .filter(a -> a.getStart().toLocalDate().equals(day))
                .toList();
    }

    public List<Appointment> getAppointments() { return List.copyOf(appointments); }

    public List<Appointment> upcoming(int limit) {
        return upcoming(limit, LocalDateTime.now());
    }

    public List<Appointment> upcoming(int limit, LocalDateTime now) {
        if (limit < 0) throw new IllegalArgumentException("limit must not be negative");
        return appointments.stream()
                .filter(a -> a.getEnd().isAfter(now))
                .limit(limit).toList();
    }
}
