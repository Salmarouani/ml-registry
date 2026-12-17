package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record UserPreview(
    UUID id,
    String title,
    String firstName,
    String lastName,
    String picture
) {
}
