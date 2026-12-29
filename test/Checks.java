import java.util.*;

public class Checks {
  public static void main(String[] args) throws Exception {
    var r = new Random(34);
    for (int i = 0; i < 80; i++) {
      var engine = new Engine(List.of("a", "a", "b"), 5);
      List<Engine.Event> e = new ArrayList<>();
      for (int j = 0; j < 12; j++)
        e.add(new Engine.Event(j, "x", j % 3 == 2 ? "b" : "a", "id" + j));
      Collections.shuffle(e, r);
      for (var v : e) {
        assert engine.accept(v);
        assert !engine.accept(v);
      }
      var found = new ArrayList<>(engine.advance(4));
      found.addAll(engine.advance(11));
      int count = 0;
      for (int a = 0; a < 12; a++)
        for (int b = a + 1; b < 12; b++)
          for (int c = b + 1; c < 12; c++)
            if (a % 3 != 2 && b % 3 != 2 && c % 3 == 2 && c - a <= 5) count++;
      assert found.size() == count;
      assert new HashSet<>(found).size() == count;
      assert !engine.accept(new Engine.Event(11, "x", "a", "late"));
    }
    // Equal-time events arrive backwards. IDs must break ties within each key.
    var keyed = new Engine(List.of("open", "close"), 0);
    assert keyed.accept(new Engine.Event(7, "x", "close", "c"));
    assert keyed.accept(new Engine.Event(7, "y", "open", "b"));
    assert keyed.accept(new Engine.Event(7, "x", "open", "a"));
    assert keyed.advance(6).isEmpty();
    assert keyed.advance(7).equals(List.of(List.of("a", "c")));
    assert keyed.advance(7).isEmpty();
    assert keyed.accept(new Engine.Event(8, "y", "close", "d"));
    assert keyed.advance(8).isEmpty();
    System.out.println("All assertions passed");
  }
}
