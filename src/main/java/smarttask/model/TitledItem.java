package smarttask.model;

import java.time.LocalDate;

/** Small common view for lists/reminders. No shared start/end state, so Liskov is preserved. */
public interface TitledItem {
  String getTitle();

  LocalDate relevantDate();
}
