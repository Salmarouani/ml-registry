package ma.inpt.mlregistry.dto.response;

import java.util.List;

public record ListResponse<T>(
    List<T> data,
    long total,
    int page,
    int limit
) {
}
