import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;
@Target({ElementType.FIELD, ElementType.METHOD})
@interface TA {
}
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@interface TB {
}
class CopyableAnnotationsTargetFilter {
	@TA
	@TB
	List<String> foo;
	@TA
	@TB
	@java.lang.SuppressWarnings("all")
	@lombok.Generated
	public List<String> getFoo() {
		return this.foo;
	}
	@java.lang.SuppressWarnings("all")
	@lombok.Generated
	public CopyableAnnotationsTargetFilter(@TB final List<String> foo) {
		this.foo = foo;
	}
}