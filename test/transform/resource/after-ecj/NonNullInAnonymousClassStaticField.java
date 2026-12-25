import lombok.NonNull;
public class NonNullInAnonymousClassStaticField {
  public interface M {
    String map(String s);
  }
  public static final M MAPPER = new M() {
    x() {
      super();
    }
    public @Override String map(@NonNull String s) {
      if ((s == null))
          {
            throw new java.lang.NullPointerException("s is marked non-null but is null");
          }
      return s.trim();
    }
  };
  <clinit>() {
  }
  public NonNullInAnonymousClassStaticField() {
    super();
  }
}
