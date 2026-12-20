package smarttask.algorithm;

import java.time.LocalDate;
import java.util.List;
import smarttask.model.Task;

public interface TaskScorer {
  record Score(int value, List<String> reasons) {}

  Score score(Task task, LocalDate today, int dependentCount);
}
