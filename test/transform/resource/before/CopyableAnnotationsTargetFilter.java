//CONF: lombok.copyableAnnotations += TA
//CONF: lombok.copyableAnnotations += TB
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.List;
@Target({ElementType.FIELD, ElementType.METHOD})
@interface TA {
}
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@interface TB {
}
@lombok.Getter
@lombok.AllArgsConstructor
class CopyableAnnotationsTargetFilter {
	@TA @TB List<String> foo;
}