import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;
@Target({ElementType.FIELD, ElementType.METHOD}) @interface TA {
}
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER}) @interface TB {
}
@lombok.Getter @lombok.AllArgsConstructor class CopyableAnnotationsTargetFilter {
  @TA @TB List<String> foo;
  public @TA @TB @java.lang.SuppressWarnings("all") @lombok.Generated List<String> getFoo() {
    return this.foo;
  }
  public @java.lang.SuppressWarnings("all") @lombok.Generated CopyableAnnotationsTargetFilter(final @TB List<String> foo) {
    super();
    this.foo = foo;
  }
}