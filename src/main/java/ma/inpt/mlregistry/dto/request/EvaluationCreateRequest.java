package ma.inpt.mlregistry.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;
import java.util.*;

public record EvaluationCreateRequest(
    @NotNull @Pattern(regexp = "accuracy|f1|auc|rmse|mae") String metric,
    @NotNull Double value,
    @Size(min = 2, max = 100) String datasetName,
    @Size(min = 2, max = 500) String comment,
    @NotNull UUID author,
    @NotNull UUID model
) {
}
