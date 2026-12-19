package smarttask.algorithm;
import smarttask.model.Task; import java.time.Duration; import java.util.*;
/** Critical path in O(V+E) using topological order. Durations in minutes. */
public class CriticalPathCalculator{
 public record Timing(long earliestStart,long latestStart,long slack){}
 public record Result(Map<UUID,Timing> timings,List<UUID> criticalPath,long projectDurationMinutes){}
 public Result calculate(Collection<Task> tasks,DependencyGraph graph){
  Map<UUID,Task> byId=new HashMap<>();tasks.forEach(t->{byId.put(t.getId(),t);graph.addNode(t.getId());});
  List<UUID> order=graph.topologicalOrder().stream().filter(byId::containsKey).toList();
  Map<UUID,Long> es=new HashMap<>(),ef=new HashMap<>();
  for(UUID id:order){long start=graph.prerequisitesOf(id).stream().filter(ef::containsKey).mapToLong(ef::get).max().orElse(0);es.put(id,start);ef.put(id,start+byId.get(id).getEstimatedDuration().toMinutes());}
  long project=ef.values().stream().mapToLong(Long::longValue).max().orElse(0);
  Map<UUID,Long> lf=new HashMap<>(),ls=new HashMap<>();
  for(int i=order.size()-1;i>=0;i--){UUID id=order.get(i);long finish=graph.dependentsOf(id).stream().filter(ls::containsKey).mapToLong(ls::get).min().orElse(project);lf.put(id,finish);ls.put(id,finish-byId.get(id).getEstimatedDuration().toMinutes());}
  Map<UUID,Timing> timings=new LinkedHashMap<>();List<UUID> critical=new ArrayList<>();
  for(UUID id:order){long slack=ls.get(id)-es.get(id);timings.put(id,new Timing(es.get(id),ls.get(id),slack));if(slack==0)critical.add(id);}
  return new Result(timings,critical,project);}
}
