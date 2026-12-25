import java.util.ArrayList;
import java.util.List;
public class SuperBuilderDefaultIssue4107 {
	public static class SomeDTO {
		private List<String> otherDTOList;
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		private static List<String> $default$otherDTOList() {
			return new ArrayList<>();
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public static abstract class SomeDTOBuilder<C extends SuperBuilderDefaultIssue4107.SomeDTO, B extends SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<C, B>> {
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			private boolean otherDTOList$set;
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			private List<String> otherDTOList$value;
			/**
			 * @return {@code this}.
			 */
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			public B otherDTOList(final List<String> otherDTOList) {
				this.otherDTOList$value = otherDTOList;
				otherDTOList$set = true;
				return self();
			}
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			protected abstract B self();
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			public abstract C build();
			@java.lang.Override
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			public java.lang.String toString() {
				return "SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder(otherDTOList$value=" + this.otherDTOList$value + ")";
			}
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		private static final class SomeDTOBuilderImpl extends SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<SuperBuilderDefaultIssue4107.SomeDTO, SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl> {
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			private SomeDTOBuilderImpl() {
			}
			@java.lang.Override
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			protected SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl self() {
				return this;
			}
			@java.lang.Override
			@java.lang.SuppressWarnings("all")
			@lombok.Generated
			public SuperBuilderDefaultIssue4107.SomeDTO build() {
				return new SuperBuilderDefaultIssue4107.SomeDTO(this);
			}
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		protected SomeDTO(final SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<?, ?> b) {
			if (b.otherDTOList$set) this.otherDTOList = b.otherDTOList$value;
			 else this.otherDTOList = SuperBuilderDefaultIssue4107.SomeDTO.$default$otherDTOList();
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public static SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<?, ?> builder() {
			return new SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl();
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public List<String> getOtherDTOList() {
			return this.otherDTOList;
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public void setOtherDTOList(final List<String> otherDTOList) {
			this.otherDTOList = otherDTOList;
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public SomeDTO() {
			this.otherDTOList = SomeDTO.$default$otherDTOList();
		}
		@java.lang.SuppressWarnings("all")
		@lombok.Generated
		public SomeDTO(final List<String> otherDTOList) {
			this.otherDTOList = otherDTOList;
		}
	}
}