package ma.inpt.mlregistry.service;

import ma.inpt.mlregistry.dto.response.ListResponse;
import ma.inpt.mlregistry.repository.MLModelRepository;
import ma.inpt.mlregistry.util.ApiParams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TagService {
    private final MLModelRepository models;

    public TagService(MLModelRepository models) {
        this.models = models;
    }

    public ListResponse<String> list(int page, int limit) {
        ApiParams.validatePage(page, limit);
        List<String> tags = models.findAllTags();
        int start = (int) Math.min((long) page * limit, tags.size());
        int end = Math.min(start + limit, tags.size());
        return new ListResponse<>(tags.subList(start, end), tags.size(), page, limit);
    }
}
