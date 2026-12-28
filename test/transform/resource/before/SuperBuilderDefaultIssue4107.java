import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

public class SuperBuilderDefaultIssue4107 {
	@Getter
	@Setter
	@SuperBuilder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SomeDTO {
		@Builder.Default
		private List<String> otherDTOList = new ArrayList<>();
	}
}