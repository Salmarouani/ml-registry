package ma.inpt.mlregistry.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;
import java.util.*;

public record ModelCreateRequest(
    @NotBlank @Size(min = 3, max = 50) String name,
    @Size(min = 6, max = 1000) String description,
    @NotBlank @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other") String framework,
    @NotBlank @Size(min = 1, max = 255) String version,
    @URL @Size(min = 6, max = 200) String artifactUrl,
    @Min(0) @Max(0) Long downloads,
    List<@NotBlank @Size(max = 255) String> tags,
    @NotNull UUID owner
) {
}
