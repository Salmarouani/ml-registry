package ma.inpt.mlregistry.dto.response;

import java.time.*;
import java.util.*;

public record LocationResponse(
    String street,
    String city,
    String state,
    String country,
    String timezone
) {
}
