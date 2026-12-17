package ma.inpt.mlregistry.dto.response;

import java.util.List;

public record UserListResponse(
        List<UserResponse> data,
        long total,
        int page,
        int limit
) {
}