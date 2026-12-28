import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;
public class SuperBuilderDefaultIssue4107 {
  public static @Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor class SomeDTO {
    public static abstract @java.lang.SuppressWarnings("all") @lombok.Generated class SomeDTOBuilder<C extends SuperBuilderDefaultIssue4107.SomeDTO, B extends SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<C, B>> {
      private @java.lang.SuppressWarnings("all") @lombok.Generated List<String> otherDTOList$value;
      private @java.lang.SuppressWarnings("all") @lombok.Generated boolean otherDTOList$set;
      public SomeDTOBuilder() {
        super();
      }
      /**
       * @return {@code this}.
       */
      public @java.lang.SuppressWarnings("all") @lombok.Generated B otherDTOList(final List<String> otherDTOList) {
        this.otherDTOList$value = otherDTOList;
        otherDTOList$set = true;
        return self();
      }
      protected abstract @java.lang.SuppressWarnings("all") @lombok.Generated B self();
      public abstract @java.lang.SuppressWarnings("all") @lombok.Generated C build();
      public @java.lang.Override @java.lang.SuppressWarnings("all") @lombok.Generated java.lang.String toString() {
        return (("SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder(otherDTOList$value=" + this.otherDTOList$value) + ")");
      }
    }
    private static final @java.lang.SuppressWarnings("all") @lombok.Generated class SomeDTOBuilderImpl extends SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<SuperBuilderDefaultIssue4107.SomeDTO, SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl> {
      private SomeDTOBuilderImpl() {
        super();
      }
      protected @java.lang.Override @java.lang.SuppressWarnings("all") @lombok.Generated SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl self() {
        return this;
      }
      public @java.lang.Override @java.lang.SuppressWarnings("all") @lombok.Generated SuperBuilderDefaultIssue4107.SomeDTO build() {
        return new SuperBuilderDefaultIssue4107.SomeDTO(this);
      }
    }
    private @Builder.Default List<String> otherDTOList;
    private static @java.lang.SuppressWarnings("all") @lombok.Generated List<String> $default$otherDTOList() {
      return new ArrayList<>();
    }
    protected @java.lang.SuppressWarnings("all") @lombok.Generated SomeDTO(final SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<?, ?> b) {
      super();
      if (b.otherDTOList$set)
          this.otherDTOList = b.otherDTOList$value;
      else
          this.otherDTOList = SuperBuilderDefaultIssue4107.SomeDTO.$default$otherDTOList();
    }
    public static @java.lang.SuppressWarnings("all") @lombok.Generated SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilder<?, ?> builder() {
      return new SuperBuilderDefaultIssue4107.SomeDTO.SomeDTOBuilderImpl();
    }
    public @java.lang.SuppressWarnings("all") @lombok.Generated List<String> getOtherDTOList() {
      return this.otherDTOList;
    }
    public @java.lang.SuppressWarnings("all") @lombok.Generated void setOtherDTOList(final List<String> otherDTOList) {
      this.otherDTOList = otherDTOList;
    }
    public @java.lang.SuppressWarnings("all") @lombok.Generated SomeDTO() {
      super();
      this.otherDTOList = SomeDTO.$default$otherDTOList();
    }
    public @java.lang.SuppressWarnings("all") @lombok.Generated SomeDTO(final List<String> otherDTOList) {
      super();
      this.otherDTOList = otherDTOList;
    }
  }
  public SuperBuilderDefaultIssue4107() {
    super();
  }
}
