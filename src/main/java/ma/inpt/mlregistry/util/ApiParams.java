package ma.inpt.mlregistry.util;

import ma.inpt.mlregistry.dto.response.ListResponse;
import ma.inpt.mlregistry.exception.ParamsNotValidException;
import org.springframework.data.domain.*;
import java.util.*;
import java.util.function.Function;

public final class ApiParams {
    private ApiParams() {}

    public static UUID id(String raw) {
        if (raw == null || !raw.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"))
            throw new ParamsNotValidException("Invalid UUID");
        return UUID.fromString(raw);
    }

    public static void validatePage(int page, int limit) {
        if (page < 0 || limit < 1 || limit > 100 || (long) page * limit > Integer.MAX_VALUE)
            throw new ParamsNotValidException("Page must be nonnegative, limit 1 to 100, and offset within integer range");
    }

    public static Pageable pageable(int page, int limit, String dateField) {
        validatePage(page, limit);
        return PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, dateField, "id"));
    }

    public static <T,R> ListResponse<R> response(Page<T> data, Function<T,R> mapper) {
        return new ListResponse<>(data.getContent().stream().map(mapper).toList(),
                data.getTotalElements(), data.getNumber(), data.getSize());
    }
}
