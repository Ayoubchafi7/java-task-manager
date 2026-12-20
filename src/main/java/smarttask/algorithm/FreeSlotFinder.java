package smarttask.algorithm;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import smarttask.model.Appointment;
import smarttask.model.TimeSlot;

/** Merge occupied intervals, then read the gaps. O(n log n). */
public class FreeSlotFinder {
  public List<TimeSlot> findFreeSlots(
      List<Appointment> appointments, TimeSlot work, Duration buffer) {
    List<TimeSlot> busy = new ArrayList<>();
    for (Appointment a : appointments) {
      LocalDateTime s = a.getStart().minus(buffer), e = a.getEnd().plus(buffer);
      if (e.isAfter(work.start()) && s.isBefore(work.end()))
        busy.add(
            new TimeSlot(
                s.isBefore(work.start()) ? work.start() : s,
                e.isAfter(work.end()) ? work.end() : e));
    }
    busy.sort(Comparator.comparing(TimeSlot::start));
    List<TimeSlot> free = new ArrayList<>();
    LocalDateTime cursor = work.start();
    for (TimeSlot slot : busy) {
      if (slot.start().isAfter(cursor)) free.add(new TimeSlot(cursor, slot.start()));
      if (slot.end().isAfter(cursor)) cursor = slot.end();
    }
    if (cursor.isBefore(work.end())) free.add(new TimeSlot(cursor, work.end()));
    return free;
  }
}
