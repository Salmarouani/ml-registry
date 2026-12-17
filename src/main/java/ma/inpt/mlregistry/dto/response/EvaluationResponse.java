package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record EvaluationResponse(
    UUID id,
    String metric,
    double value,
    String datasetName,
    String comment,
    UserPreview author,
    UUID model,
    Instant publishDate
) {
}
