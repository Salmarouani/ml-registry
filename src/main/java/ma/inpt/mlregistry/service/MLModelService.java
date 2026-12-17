package ma.inpt.mlregistry.service;

import ma.inpt.mlregistry.dto.request.*;
import ma.inpt.mlregistry.dto.response.*;
import ma.inpt.mlregistry.exception.*;
import ma.inpt.mlregistry.mapper.RegistryMapper;
import ma.inpt.mlregistry.model.*;
import ma.inpt.mlregistry.repository.*;
import ma.inpt.mlregistry.util.ApiParams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class MLModelService {
    private final MLModelRepository models;
    private final UserRepository users;
    private final EvaluationRepository evaluations;

    public MLModelService(MLModelRepository models, UserRepository users, EvaluationRepository evaluations) {
        this.models = models;
        this.users = users;
        this.evaluations = evaluations;
    }

    public MLModel findModel(UUID id) {
        return models.findById(id).orElseThrow(() -> new ResourceNotFoundException("Model not found: " + id));
    }

    public ListResponse<ModelPreview> list(int page, int limit) {
        return ApiParams.response(models.findAll(ApiParams.pageable(page, limit, "publishDate")), RegistryMapper::modelPreview);
    }

    public ListResponse<ModelPreview> byOwner(UUID id, int page, int limit) {
        var pageable = ApiParams.pageable(page, limit, "publishDate");
        if (!users.existsById(id)) throw new ResourceNotFoundException("User not found: " + id);
        return ApiParams.response(models.findByOwner_Id(id, pageable), RegistryMapper::modelPreview);
    }

    public ListResponse<ModelPreview> byTag(String tag, int page, int limit) {
        var pageable = ApiParams.pageable(page, limit, "publishDate");
        if (tag.isBlank() || tag.length() > 255) throw new ParamsNotValidException("Invalid tag");
        return ApiParams.response(models.findByTag(tag, pageable), RegistryMapper::modelPreview);
    }

    public ModelResponse get(UUID id) {
        return RegistryMapper.modelFull(findModel(id));
    }

    @Transactional
    public ModelResponse create(ModelCreateRequest r) {
        User owner = users.findById(r.owner())
                .orElseThrow(() -> new BodyNotValidException("Owner does not exist"));
        MLModel m = new MLModel();
        m.setName(r.name());
        m.setDescription(r.description());
        m.setFramework(r.framework());
        m.setVersion(r.version());
        m.setArtifactUrl(r.artifactUrl());
        m.setDownloads(0);
        if (r.tags() != null) m.setTags(cleanTags(r.tags()));
        m.setOwner(owner);
        return RegistryMapper.modelFull(models.saveAndFlush(m));
    }

    @Transactional
    public ModelResponse update(UUID id, ModelUpdateRequest r) {
        MLModel m = findModel(id);
        if (r.name() != null) {
            if (r.name().isBlank()) throw new BodyNotValidException("Name cannot be blank");
            m.setName(r.name());
        }
        if (r.description() != null) m.setDescription(r.description());
        if (r.framework() != null) m.setFramework(r.framework());
        if (r.version() != null) {
            if (r.version().isBlank()) throw new BodyNotValidException("Version cannot be blank");
            m.setVersion(r.version());
        }
        if (r.artifactUrl() != null) m.setArtifactUrl(r.artifactUrl());
        if (r.downloads() != null) m.setDownloads(r.downloads());
        if (r.tags() != null) {
            m.getTags().clear();
            m.getTags().addAll(cleanTags(r.tags()));
        }
        return RegistryMapper.modelFull(models.saveAndFlush(m));
    }

    @Transactional
    public UUID delete(UUID id) {
        MLModel m = findModel(id);
        evaluations.deleteForModel(id);
        models.delete(m);
        models.flush();
        return id;
    }

    private List<String> cleanTags(List<String> tags) {
        return new ArrayList<>(tags.stream().map(String::trim).distinct().toList());
    }
}
