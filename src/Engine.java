import java.util.*;

public final class Engine {
  public record Event(long time, String key, String kind, String id) {}

  private record Partial(long start, List<String> ids) {}

  private final PriorityQueue<Event> backlog =
      new PriorityQueue<>(Comparator.comparingLong(Event::time).thenComparing(Event::id));
  private final Map<String, List<Partial>> partials = new HashMap<>();
  private final Set<String> seen = new HashSet<>();
  private final List<String> pattern;
  private final long span;
  private long watermark = -1;

  public Engine(List<String> pattern, long span) {
    if (span < 0 || pattern.isEmpty()) throw new IllegalArgumentException();
    this.pattern = List.copyOf(pattern);
    this.span = span;
  }

  public boolean accept(Event e) {
    if (e.time <= watermark || e.id == null || !seen.add(e.id)) return false;
    backlog.add(e);
    return true;
  }

  public List<List<String>> advance(long limit) {
    if (limit < watermark) throw new IllegalArgumentException();
    watermark = limit;
    List<List<String>> out = new ArrayList<>();
    while (!backlog.isEmpty() && backlog.peek().time <= limit) {
      var e = backlog.remove();
      var active = partials.computeIfAbsent(e.key, k -> new ArrayList<>());
      active.removeIf(v -> e.time - v.start > span);
      var candidates = new ArrayList<>(active);
      candidates.add(new Partial(e.time, List.of()));
      for (Partial v : candidates)
        if (pattern.get(v.ids.size()).equals(e.kind)) {
          var ids = new ArrayList<>(v.ids);
          ids.add(e.id);
          if (ids.size() == pattern.size()) out.add(List.copyOf(ids));
          else active.add(new Partial(v.start, ids));
        }
    }
    partials.values().forEach(list -> list.removeIf(v -> limit - v.start > span));
    partials.values().removeIf(List::isEmpty);
    return out;
  }
}
