package navalide;
import java.util.*;
/** Java 8 compatibility helpers (no external dependencies). */
final class Compat {
  private Compat() {}
  @SafeVarargs static <T> List<T> list(T... xs) { return Collections.unmodifiableList(new ArrayList<T>(Arrays.asList(xs))); }
  static <T> List<T> copyList(Collection<? extends T> xs) { return Collections.unmodifiableList(new ArrayList<T>(xs)); }
}
