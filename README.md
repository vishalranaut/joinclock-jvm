# joinclock-jvm

Detect overlapping event patterns despite out-of-order delivery.

Feed out-of-order events to a priority queue sorted by event time and ID. A monotonic watermark releases ready events to a keyed subsequence automaton. Expire incomplete matches by their start time, preserve overlapping prefixes, and emit each unique sequence of IDs once.

## Run the checks

Use JDK 21. From the repository root run the same checks as CI.

```sh
bash verify.sh
```

## Executable example

[Source](src/Engine.java) · [Full test suite](test/Checks.java) · [Design decision](docs/design.md)

Compare event-time matches with a subsequence enumeration over small generated inputs. Test overlapping matches and late arrivals. The following example is the full contents of `test/Checks.java`.

```java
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
    System.out.println("All assertions passed");
  }
}
```

## Limits

The caller sets a strict watermark and a finite pattern length. All matching subsequences are reported. Partial matches can grow combinatorially and event IDs are retained for deduplication.

## Further work

Add pattern grammar. See [contribution notes](CONTRIBUTING.md) and [license](LICENSE).
