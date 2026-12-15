import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment {
    private final String title;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final String location;

    public Appointment(String title, LocalDateTime start, LocalDateTime end, String location) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title must not be empty");
        this.title = title.trim();
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        if (!end.isAfter(start)) throw new IllegalArgumentException("end must be after start");
        this.location = location == null ? "" : location.trim();
    }

    public String getTitle() { return title; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public String getLocation() { return location; }
    public boolean overlaps(Appointment other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override public String toString() {
        return start + " - " + end.toLocalTime() + " | " + title
                + (location.isEmpty() ? "" : " | " + location);
    }
}
