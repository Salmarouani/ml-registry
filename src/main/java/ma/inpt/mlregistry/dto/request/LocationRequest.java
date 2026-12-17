package ma.inpt.mlregistry.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;
import java.util.*;

public record LocationRequest(
    @Size(min = 5, max = 100) String street,
    @Size(min = 2, max = 30) String city,
    @Size(min = 2, max = 30) String state,
    @Size(min = 2, max = 30) String country,
    @Pattern(regexp = "^[+-](?:[0-9]|0[0-9]|1[0-4]):[0-5][0-9]$") String timezone
) {
}
