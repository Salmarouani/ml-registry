package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record ModelPreview(
    UUID id,
    String name,
    String description,
    String framework,
    String version,
    long downloads,
    List<String> tags,
    Instant publishDate,
    UserPreview owner
) {
}
