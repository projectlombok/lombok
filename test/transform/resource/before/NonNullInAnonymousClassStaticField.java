import lombok.NonNull;

public class NonNullInAnonymousClassStaticField {
	public interface M {
		String map(String s);
	}
	
	public static final M MAPPER = new M() {
		@Override public String map(@NonNull String s) {
			return s.trim();
		}
	};
}