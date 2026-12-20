package smarttask.algorithm;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import smarttask.exception.CyclicDependencyException;

/**
 * Adjacency-list dependency graph. Edge prerequisite -> dependent. Kahn topological sort and DFS
 * cycle detection both run in O(V+E).
 */
public class DependencyGraph {
  private final Map<UUID, Set<UUID>> edges = new LinkedHashMap<>();
  private final Map<UUID, Set<UUID>> prerequisites = new LinkedHashMap<>();

  /** Returns an independent copy, so callers cannot change this graph. */
  public DependencyGraph copy() {
    DependencyGraph copy = new DependencyGraph();
    edges.keySet().forEach(copy::addNode);
    edges.forEach(
        (prerequisite, dependents) ->
            dependents.forEach(dependent -> copy.addDependency(prerequisite, dependent)));
    return copy;
  }

  public void addNode(UUID id) {
    edges.putIfAbsent(id, new LinkedHashSet<>());
    prerequisites.putIfAbsent(id, new LinkedHashSet<>());
  }

  public void addDependency(UUID prerequisite, UUID dependent) {
    addNode(prerequisite);
    addNode(dependent);
    edges.get(prerequisite).add(dependent);
    prerequisites.get(dependent).add(prerequisite);
  }

  public Set<UUID> prerequisitesOf(UUID id) {
    return Set.copyOf(prerequisites.getOrDefault(id, Set.of()));
  }

  public Set<UUID> dependentsOf(UUID id) {
    return Set.copyOf(edges.getOrDefault(id, Set.of()));
  }

  public boolean isBlocked(UUID id, Set<UUID> completed) {
    return prerequisitesOf(id).stream().anyMatch(p -> !completed.contains(p));
  }

  /** Kahn's algorithm, O(V+E). */
  public List<UUID> topologicalOrder() {
    Map<UUID, Integer> indegree = new HashMap<>();
    edges.keySet().forEach(id -> indegree.put(id, prerequisites.get(id).size()));
    ArrayDeque<UUID> queue = new ArrayDeque<>();
    indegree.forEach(
        (id, d) -> {
          if (d == 0) queue.add(id);
        });
    List<UUID> out = new ArrayList<>();
    while (!queue.isEmpty()) {
      UUID id = queue.remove();
      out.add(id);
      for (UUID next : edges.get(id))
        if (indegree.merge(next, -1, Integer::sum) == 0) queue.add(next);
    }
    if (out.size() != edges.size()) throw new CyclicDependencyException(findCycle());
    return out;
  }

  /** Three-colour DFS, O(V+E), returns a concrete cycle path. */
  public List<UUID> findCycle() {
    Map<UUID, Integer> colour = new HashMap<>();
    ArrayDeque<UUID> stack = new ArrayDeque<>();
    for (UUID id : edges.keySet()) {
      List<UUID> c = dfs(id, colour, stack);
      if (!c.isEmpty()) return c;
    }
    return List.of();
  }

  private List<UUID> dfs(UUID id, Map<UUID, Integer> colour, ArrayDeque<UUID> stack) {
    if (colour.getOrDefault(id, 0) != 0) return List.of();
    colour.put(id, 1);
    stack.addLast(id);
    for (UUID next : edges.getOrDefault(id, Set.of())) {
      if (colour.getOrDefault(next, 0) == 1) {
        List<UUID> path = new ArrayList<>(stack);
        List<UUID> cycle = new ArrayList<>(path.subList(path.indexOf(next), path.size()));
        cycle.add(next);
        return cycle;
      }
      if (colour.getOrDefault(next, 0) == 0) {
        List<UUID> c = dfs(next, colour, stack);
        if (!c.isEmpty()) return c;
      }
    }
    stack.removeLast();
    colour.put(id, 2);
    return List.of();
  }
}
