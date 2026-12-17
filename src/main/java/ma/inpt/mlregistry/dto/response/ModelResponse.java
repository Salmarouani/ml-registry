package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record ModelResponse(
    UUID id,
    String name,
    String description,
    String framework,
    String version,
    String artifactUrl,
    long downloads,
    List<String> tags,
    Instant publishDate,
    UserPreview owner
) {
}
