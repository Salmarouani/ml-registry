package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record UserResponse(
    UUID id,
    String title,
    String firstName,
    String lastName,
    String email,
    String organization,
    LocalDate dateOfBirth,
    Instant registerDate,
    String phone,
    String picture,
    LocationResponse location
) {
}
