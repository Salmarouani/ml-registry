package ma.inpt.mlregistry.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;
import java.util.*;

public record UserUpdateRequest(
    @Pattern(regexp = "mr|miss|dr|") String title,
    @Size(min = 2, max = 50) String firstName,
    @Size(min = 2, max = 50) String lastName,
    @Size(min = 2, max = 100) String organization,
    @PastOrPresent LocalDate dateOfBirth,
    @Size(max = 255) String phone,
    @URL @Size(max = 500) String picture,
    @Valid LocationRequest location
) {
}
