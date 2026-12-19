package smarttask.algorithm;
import smarttask.model.Task; import java.time.LocalDate; import java.util.List;
public interface TaskScorer{ record Score(int value,List<String> reasons){} Score score(Task task,LocalDate today,int dependentCount); }
